package ma.damanecash.dashboard.service;

import ma.damanecash.dashboard.dto.*;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class DashboardService {

    @PersistenceContext
    private EntityManager entityManager;

    private record FiltrePeriode(boolean plage, LocalDate debut, LocalDate fin) {}

    private FiltrePeriode resoudreFiltrePeriode(Integer annee, Integer mois,
                                                   String dateDebut, String dateFin) {
        boolean hasDebut = dateDebut != null && !dateDebut.isBlank();
        boolean hasFin = dateFin != null && !dateFin.isBlank();
        boolean hasAnnee = annee != null;
        boolean hasMois = mois != null;

        if (hasDebut && !hasFin || !hasDebut && hasFin) {
            throw new IllegalArgumentException("Renseignez les deux dates (dateDebut et dateFin).");
        }

        boolean plage = hasDebut && hasFin;
        boolean moisFiltre = hasAnnee || hasMois;

        if (plage && moisFiltre) {
            throw new IllegalArgumentException(
                    "Utilisez soit année/mois, soit dateDebut/dateFin, pas les deux.");
        }

        if (plage) {
            LocalDate debut = LocalDate.parse(dateDebut);
            LocalDate fin = LocalDate.parse(dateFin);
            if (debut.isAfter(fin)) {
                throw new IllegalArgumentException(
                        "dateDebut doit être antérieure ou égale à dateFin.");
            }
            return new FiltrePeriode(true, debut, fin);
        }

        return new FiltrePeriode(false, null, null);
    }

    private void appliquerFiltrePeriodeSql(StringBuilder sql, FiltrePeriode periode,
                                            Integer annee, Integer mois) {
        if (periode.plage()) {
            sql.append(" AND date_jour BETWEEN :dateDebut AND :dateFin ");
        } else {
            if (annee != null) sql.append(" AND annee = :annee ");
            if (mois != null)  sql.append(" AND mois = :mois ");
        }
    }

    private void setParametresPeriode(Query query, FiltrePeriode periode,
                                      Integer annee, Integer mois) {
        if (periode.plage()) {
            query.setParameter("dateDebut", periode.debut());
            query.setParameter("dateFin", periode.fin());
        } else {
            if (annee != null) query.setParameter("annee", annee);
            if (mois != null)  query.setParameter("mois", mois);
        }
    }

    public KpiGlobalDTO getKpiGlobaux(Integer annee, Integer mois, String region,
                                        String typeAgence, String produit, String productType,
                                        String societe, String societeId) {

        StringBuilder sql = new StringBuilder("""
            SELECT
                COALESCE(SUM(ca_ttc), 0)            AS ca_total_ttc,
                COALESCE(SUM(ca_ht), 0)              AS ca_total_ht,
                COALESCE(SUM(commission_ttc), 0)     AS commission_totale_ttc,
                COALESCE(SUM(commission_ht), 0)      AS commission_totale_ht,
                COALESCE(SUM(reste_ttc), 0)          AS reste_total_ttc,
                COALESCE(SUM(reste_ht), 0)           AS reste_total_ht,
                COUNT(DISTINCT Reference_ID)          AS nb_transactions,
                COUNT(DISTINCT Shop_id)               AS nb_points_de_vente_actifs
            FROM t_ca_transactions
            WHERE 1=1
            """);

        ajouterFiltresCommuns(sql, annee, mois, region, typeAgence, produit, productType, societe, societeId);

        Query query = entityManager.createNativeQuery(sql.toString());
        appliquerParametres(query, annee, mois, region, typeAgence, produit, productType, societe, societeId);

        Object[] resultat = (Object[]) query.getSingleResult();

        return new KpiGlobalDTO(
                (BigDecimal) resultat[0],
                (BigDecimal) resultat[1],
                (BigDecimal) resultat[2],
                (BigDecimal) resultat[3],
                (BigDecimal) resultat[4],
                (BigDecimal) resultat[5],
                ((Number) resultat[6]).longValue(),
                ((Number) resultat[7]).longValue()
        );
    }

  
    public List<RepartitionDTO> getRepartitionPar(String colonne, Integer annee, Integer mois,
                                                     String region, String typeAgence,
                                                     String produit, String productType,
                                                     String societe, String societeId,
                                                     Boolean cumule, int limit) {

        List<String> colonnesAutorisees = List.of("region", "agence_nom", "produit", "type_agence", "Company_Name", "ville", "product_type");
        if (!colonnesAutorisees.contains(colonne)) {
            throw new IllegalArgumentException("Colonne de répartition non autorisée : " + colonne);
        }

        StringBuilder sql = new StringBuilder("""
            SELECT
                %s AS libelle,
                COALESCE(SUM(ca_ttc), 0) AS ca_ttc,
                COUNT(DISTINCT Reference_ID) AS nb_transactions
            FROM t_ca_transactions
            WHERE 1=1
            """.formatted(colonne));

        appliquerFiltrePeriodeMoisOuCumule(sql, annee, mois, cumule);
        ajouterFiltresMetier(sql, region, typeAgence, produit, productType, societe, societeId, null);
        sql.append(" GROUP BY ").append(colonne)
           .append(" ORDER BY ca_ttc DESC LIMIT ").append(limit);

        Query query = entityManager.createNativeQuery(sql.toString());
        appliquerParametresPeriodeMoisOuCumule(query, annee, mois, cumule);
        appliquerParametresMetier(query, region, typeAgence, produit, productType, societe, societeId, null);

        @SuppressWarnings("unchecked")
        List<Object[]> resultats = query.getResultList();

        List<RepartitionDTO> dtos = resultats.stream()
                .map(r -> new RepartitionDTO(
                        (String) r[0],
                        (BigDecimal) r[1],
                        ((Number) r[2]).longValue()))
                .collect(Collectors.toList());

        // Calcul du pourcentage de part, une fois le total connu
        BigDecimal total = dtos.stream()
                .map(RepartitionDTO::getCaTtc)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (total.compareTo(BigDecimal.ZERO) > 0) {
            dtos.forEach(dto -> dto.setPartPourcentage(
                    dto.getCaTtc().divide(total, 4, java.math.RoundingMode.HALF_UP)
                       .multiply(BigDecimal.valueOf(100)).doubleValue()
            ));
        }

        return dtos;
    }

    /**
     * Évolution journalière du CA sur un mois donné (pour la courbe).
     */
    public List<EvolutionDTO> getEvolutionJournaliere(Integer annee, Integer mois,
                                                     String region, String ville,
                                                     String typeAgence, String agence,
                                                     String produit, String productType,
                                                     String societe, String societeId,
                                                     String familleProduit) {
        StringBuilder sql = new StringBuilder("""
            SELECT DATE_FORMAT(Date_jour, '%Y-%m-%d') AS periode,
                   COALESCE(SUM(ca_ttc), 0) AS ca_ttc
            FROM t_ca_transactions
            WHERE annee = :annee AND mois = :mois
            """);
        if (ville != null && !ville.isBlank()) {
            sql.append(" AND ville = :ville ");
        }
        if (familleProduit != null && !familleProduit.isBlank()) {
            sql.append(" AND famille_produit = :familleProduit ");
        }
        ajouterFiltresMetier(sql, region, typeAgence, produit, productType, societe, societeId, agence);
        sql.append(" GROUP BY DATE_FORMAT(Date_jour, '%Y-%m-%d') ORDER BY periode");

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("annee", annee);
        query.setParameter("mois", mois);
        if (ville != null && !ville.isBlank()) {
            query.setParameter("ville", ville);
        }
        if (familleProduit != null && !familleProduit.isBlank()) {
            query.setParameter("familleProduit", familleProduit);
        }
        appliquerParametresMetier(query, region, typeAgence, produit, productType, societe, societeId, agence);

        @SuppressWarnings("unchecked")
        List<Object[]> resultats = query.getResultList();

        return resultats.stream()
                .map(r -> new EvolutionDTO((String) r[0], (BigDecimal) r[1]))
                .collect(Collectors.toList());
    }

    /**
     * Comparaison entre DEUX PÉRIODES LIBRES (année+mois chacune),
     * pas nécessairement le même mois d'une année sur l'autre.
     */
    public ComparaisonPeriodeDTO comparerPeriodes(Integer annee1, Integer mois1,
                                                     Integer annee2, Integer mois2) {

        BigDecimal caPeriode1 = getCaPourPeriode(annee1, mois1);
        BigDecimal caPeriode2 = getCaPourPeriode(annee2, mois2);

        return new ComparaisonPeriodeDTO(caPeriode1, caPeriode2);
    }

    private BigDecimal getCaPourPeriode(Integer annee, Integer mois) {
        Query query = entityManager.createNativeQuery("""
            SELECT COALESCE(SUM(ca_ttc), 0)
            FROM t_ca_transactions
            WHERE annee = :annee AND mois = :mois
            """);
        query.setParameter("annee", annee);
        query.setParameter("mois", mois);
        return (BigDecimal) query.getSingleResult();
    }

    /**
     * Valeurs distinctes disponibles pour peupler les filtres du frontend.
     */
    public FiltresDisponiblesDTO getFiltresDisponibles(String productType) {
    int anneeActuelle = LocalDate.now().getYear();
    List<Integer> annees = List.of(anneeActuelle, anneeActuelle - 1);
    List<String> regions = entityManager
            .createNativeQuery("SELECT DISTINCT region FROM t_ca_transactions WHERE region IS NOT NULL ORDER BY region")
            .getResultList();
    List<String> typesAgence = entityManager
            .createNativeQuery("SELECT DISTINCT type_agence FROM t_ca_transactions WHERE type_agence IS NOT NULL ORDER BY type_agence")
            .getResultList();
    List<String> productTypes = entityManager
        .createNativeQuery("SELECT DISTINCT product_type FROM t_ca_transactions WHERE product_type IS NOT NULL ORDER BY product_type")
        .getResultList();
    List<String> societeIds = entityManager
        .createNativeQuery("SELECT DISTINCT Company_ID FROM t_ca_transactions WHERE Company_ID IS NOT NULL ORDER BY Company_ID")
        .getResultList();

    // La liste des produits dépend maintenant du National/International choisi
    String sqlProduits = "SELECT DISTINCT produit FROM t_ca_transactions WHERE produit IS NOT NULL";
    if (productType != null && !productType.isBlank()) {
        sqlProduits += " AND product_type = :productType";
    }
    sqlProduits += " ORDER BY produit";
    Query queryProduits = entityManager.createNativeQuery(sqlProduits);
    if (productType != null && !productType.isBlank()) {
        queryProduits.setParameter("productType", productType);
    }
    List<String> produits = queryProduits.getResultList();

    List<String> societes = entityManager
            .createNativeQuery("SELECT DISTINCT Company_Name FROM t_ca_transactions WHERE Company_Name IS NOT NULL ORDER BY Company_Name")
            .getResultList();

    return new FiltresDisponiblesDTO(annees, regions, typesAgence, produits, societes, productTypes, societeIds);
}

    // --- Méthodes utilitaires privées, pour éviter de dupliquer la
    //     construction des filtres dans chaque méthode publique ---

    private void ajouterFiltresCommuns(StringBuilder sql, Integer annee, Integer mois,
                                         String region, String typeAgence,
                                         String produit, String productType, String societe, String societeId) {
        appliquerFiltrePeriodeMoisOuCumule(sql, annee, mois, null);
        ajouterFiltresMetier(sql, region, typeAgence, produit, productType, societe, societeId, null);
    }

    private void appliquerFiltrePeriodeMoisOuCumule(StringBuilder sql, Integer annee, Integer mois, Boolean cumule) {
        if (Boolean.TRUE.equals(cumule) && annee != null && mois != null) {
            sql.append(" AND date_jour BETWEEN :dateDebut AND :dateFin ");
        } else {
            if (annee != null) sql.append(" AND annee = :annee ");
            if (mois != null)  sql.append(" AND mois = :mois ");
        }
    }

    private void ajouterFiltresMetier(StringBuilder sql, String region, String typeAgence,
                                      String produit, String productType, String societe,
                                      String societeId, String agence) {
        if (region != null && !region.isBlank())         sql.append(" AND region = :region ");
        if (typeAgence != null && !typeAgence.isBlank())  sql.append(" AND type_agence = :typeAgence ");
        if (produit != null && !produit.isBlank())        sql.append(" AND produit = :produit ");
        if (productType != null && !productType.isBlank()) sql.append(" AND product_Type = :productType ");
        if (societe != null && !societe.isBlank())         sql.append(" AND company_Name = :societe ");
        if (societeId != null && !societeId.isBlank())     sql.append(" AND Company_ID = :societeId ");
        if (agence != null && !agence.isBlank())           sql.append(" AND agence_nom = :agence ");
    }

    private void appliquerParametres(Query query, Integer annee, Integer mois,
                                       String region, String typeAgence,
                                       String produit, String productType, String societe, String societeId) {
        appliquerParametresPeriodeMoisOuCumule(query, annee, mois, null);
        appliquerParametresMetier(query, region, typeAgence, produit, productType, societe, societeId, null);
    }

    private void appliquerParametresPeriodeMoisOuCumule(Query query, Integer annee, Integer mois, Boolean cumule) {
        if (Boolean.TRUE.equals(cumule) && annee != null && mois != null) {
            LocalDate debut = LocalDate.of(annee, 1, 1);
            LocalDate fin = LocalDate.of(annee, mois, 1).with(TemporalAdjusters.lastDayOfMonth());
            query.setParameter("dateDebut", debut);
            query.setParameter("dateFin", fin);
        } else {
            if (annee != null) query.setParameter("annee", annee);
            if (mois != null)  query.setParameter("mois", mois);
        }
    }

    private void appliquerParametresMetier(Query query, String region, String typeAgence,
                                           String produit, String productType, String societe,
                                           String societeId, String agence) {
        if (region != null && !region.isBlank())         query.setParameter("region", region);
        if (typeAgence != null && !typeAgence.isBlank())  query.setParameter("typeAgence", typeAgence);
        if (produit != null && !produit.isBlank())        query.setParameter("produit", produit);
        if (productType != null && !productType.isBlank()) query.setParameter("productType", productType);
        if (societe != null && !societe.isBlank())         query.setParameter("societe", societe);
        if (societeId != null && !societeId.isBlank())     query.setParameter("societeId", societeId);
        if (agence != null && !agence.isBlank())           query.setParameter("agence", agence);
    }
 
public List<EvolutionMensuelleDTO> getEvolutionMensuelle(Integer annee) {
    Query query = entityManager.createNativeQuery("""
        SELECT mois, COALESCE(SUM(ca_ttc), 0) AS ca_ttc, COUNT(DISTINCT reference_id) AS nb_transactions
        FROM t_ca_transactions
        WHERE annee = :annee
        GROUP BY mois
        ORDER BY mois
        """);
    query.setParameter("annee", annee);

    @SuppressWarnings("unchecked")
    List<Object[]> resultats = query.getResultList();

    List<EvolutionMensuelleDTO> dtos = resultats.stream()
            .map(r -> new EvolutionMensuelleDTO(
                    ((Number) r[0]).intValue(),
                    (BigDecimal) r[1],
                    ((Number) r[2]).longValue()))
            .collect(Collectors.toList());

    // Calcul du taux d'évolution par rapport au mois précédent (dans la liste)
    for (int i = 1; i < dtos.size(); i++) {
        BigDecimal caPrecedent = dtos.get(i - 1).getCaTtc();
        BigDecimal caActuel = dtos.get(i).getCaTtc();
        if (caPrecedent.compareTo(BigDecimal.ZERO) > 0) {
            double taux = caActuel.subtract(caPrecedent)
                    .divide(caPrecedent, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
            dtos.get(i).setTauxEvolution(taux);
        }
    }

    return dtos;
}

public List<RapportLigneDTO> getRapportAgrege(String groupBy, Integer annee, Integer mois, Integer jour,
                                                String region, String typeAgence, String produit,
                                                String productType, String societe, String societeId,
                                                String agence, Boolean cumule,
                                                String dateDebut, String dateFin) {

    String periodeDebut = dateDebut;
    String periodeFin = dateFin;
    Integer filtreAnnee = annee;
    Integer filtreMois = mois;

    if (Boolean.TRUE.equals(cumule) && filtreAnnee != null && filtreMois != null
            && (periodeDebut == null || periodeDebut.isBlank())) {
        periodeDebut = LocalDate.of(filtreAnnee, 1, 1).toString();
        periodeFin = LocalDate.of(filtreAnnee, filtreMois, 1)
                .with(TemporalAdjusters.lastDayOfMonth()).toString();
        filtreAnnee = null;
        filtreMois = null;
    }

    List<String> colonnesAutorisees = List.of(
        "date_jour", "mois", "annee", "region", "agence_nom", "produit",
        "type_agence", "Company_Name", "ville", "product_type"

    );
    if (!colonnesAutorisees.contains(groupBy)) {
        throw new IllegalArgumentException("Axe de regroupement non autorisé : " + groupBy);
    }

    StringBuilder sql = new StringBuilder("""
        SELECT
            %s AS libelle,
            COUNT(DISTINCT reference_id)         AS nb_transactions,
            COALESCE(SUM(ca_ttc), 0)             AS ca_ttc,
            COALESCE(SUM(ca_ht), 0)              AS ca_ht,
            COALESCE(SUM(commission_ttc), 0)     AS commission_ttc,
            COALESCE(SUM(commission_ht), 0)      AS commission_ht,
            COALESCE(SUM(reste_ttc), 0)          AS reste_ttc,
            COALESCE(SUM(reste_ht), 0)           AS reste_ht
        FROM t_ca_transactions
        WHERE 1=1
        """.formatted(groupBy));

    FiltrePeriode periode = resoudreFiltrePeriode(filtreAnnee, filtreMois, periodeDebut, periodeFin);
    appliquerFiltrePeriodeSql(sql, periode, filtreAnnee, filtreMois);
    if (jour != null)        sql.append(" AND jour = :jour ");
    if (region != null && !region.isBlank())         sql.append(" AND region = :region ");
    if (typeAgence != null && !typeAgence.isBlank())  sql.append(" AND type_agence = :typeAgence ");
    if (produit != null && !produit.isBlank())        sql.append(" AND produit = :produit ");
    if (productType != null && !productType.isBlank()) sql.append(" AND product_type = :productType ");
    if (societe != null && !societe.isBlank())         sql.append(" AND Company_Name = :societe ");
    if (societeId != null && !societeId.isBlank())     sql.append(" AND Company_ID = :societeId ");
    if (agence != null && !agence.isBlank())           sql.append(" AND agence_nom = :agence ");
    sql.append(" GROUP BY ").append(groupBy).append(" ORDER BY ").append(groupBy);

    Query query = entityManager.createNativeQuery(sql.toString());

    setParametresPeriode(query, periode, filtreAnnee, filtreMois);
    if (jour != null)        query.setParameter("jour", jour);
    if (region != null && !region.isBlank())         query.setParameter("region", region);
    if (typeAgence != null && !typeAgence.isBlank())  query.setParameter("typeAgence", typeAgence);
    if (produit != null && !produit.isBlank())        query.setParameter("produit", produit);
    if (productType != null && !productType.isBlank()) query.setParameter("productType", productType);
    if (societe != null && !societe.isBlank())         query.setParameter("societe", societe);
    if (societeId != null && !societeId.isBlank())     query.setParameter("societeId", societeId);
    if (agence != null && !agence.isBlank())           query.setParameter("agence", agence);
    @SuppressWarnings("unchecked")
    List<Object[]> resultats = query.getResultList();

    return resultats.stream()
            .map(r -> new RapportLigneDTO(
                    String.valueOf(r[0]), ((Number) r[1]).longValue(),
                    (BigDecimal) r[2], (BigDecimal) r[3], (BigDecimal) r[4],
                    (BigDecimal) r[5], (BigDecimal) r[6], (BigDecimal) r[7]
            ))
            .collect(Collectors.toList());
}

/**
 * Rapport détaillé, transaction par transaction, avec pagination
 * obligatoire vu le volume potentiel (jusqu'à ~1,7 M lignes sans filtre).
 */
public RapportDetailPageDTO getRapportDetaille(Integer annee, Integer mois, Integer jour,
                                                 String region, String typeAgence, String produit,
                                                 String productType, String societe, String societeId,
                                                 String dateDebut, String dateFin,
                                                 int page, int taillePage) {

    FiltrePeriode periode = resoudreFiltrePeriode(annee, mois, dateDebut, dateFin);

    StringBuilder whereClause = new StringBuilder(" WHERE 1=1 ");
    appliquerFiltrePeriodeSql(whereClause, periode, annee, mois);
    if (jour != null)        whereClause.append(" AND jour = :jour ");
    if (region != null && !region.isBlank())         whereClause.append(" AND region = :region ");
    if (typeAgence != null && !typeAgence.isBlank())  whereClause.append(" AND type_agence = :typeAgence ");
    if (produit != null && !produit.isBlank())        whereClause.append(" AND produit = :produit ");
    if (productType != null && !productType.isBlank()) whereClause.append(" AND product_type = :productType ");
    if (societe != null && !societe.isBlank())         whereClause.append(" AND Company_Name = :societe ");
    if (societeId != null && !societeId.isBlank())         whereClause.append(" AND Company_ID = :societeId ");
    


    Query queryCount = entityManager.createNativeQuery("SELECT COUNT(*) FROM t_ca_transactions" + whereClause);
    appliquerParametresRapport(queryCount, annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, periode);
    long total = ((Number) queryCount.getSingleResult()).longValue();

    String sql = """
        SELECT date_jour, shop_id, agence_nom, ville, region, type_agence, Company_Name,
               produit, product_type, reference_id, ca_ttc, ca_ht, commission_ttc,
               commission_ht, reste_ttc, reste_ht
        FROM t_ca_transactions
        """ + whereClause + " ORDER BY date_jour DESC LIMIT :limit OFFSET :offset";

    Query query = entityManager.createNativeQuery(sql);
    appliquerParametresRapport(query, annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, periode);
    query.setParameter("limit", taillePage);
    query.setParameter("offset", (long) page * taillePage);

    @SuppressWarnings("unchecked")
    List<Object[]> resultats = query.getResultList();

    List<RapportDetailDTO> lignes = resultats.stream()
            .map(r -> new RapportDetailDTO(
                    (java.time.LocalDate) r[0],
                    (String) r[1], (String) r[2], (String) r[3], (String) r[4], (String) r[5],
                    (String) r[6], (String) r[7], (String) r[8], (String) r[9],
                    (BigDecimal) r[10], (BigDecimal) r[11], (BigDecimal) r[12],
                    (BigDecimal) r[13], (BigDecimal) r[14], (BigDecimal) r[15]
            ))
            .collect(Collectors.toList());

    return new RapportDetailPageDTO(lignes, total, page, taillePage);
}

private void appliquerParametresRapport(Query query, Integer annee, Integer mois, Integer jour,
                                          String region, String typeAgence, String produit,
                                          String productType, String societe, String societeId,
                                          FiltrePeriode periode) {
    setParametresPeriode(query, periode, annee, mois);
    if (jour != null)        query.setParameter("jour", jour);
    if (region != null && !region.isBlank())         query.setParameter("region", region);
    if (typeAgence != null && !typeAgence.isBlank())  query.setParameter("typeAgence", typeAgence);
    if (produit != null && !produit.isBlank())        query.setParameter("produit", produit);
    if (productType != null && !productType.isBlank()) query.setParameter("productType", productType);
    if (societe != null && !societe.isBlank())         query.setParameter("societe", societe);
    if (societeId != null && !societeId.isBlank())     query.setParameter("societeId", societeId);
}

public byte[] genererCsvAgrege(String groupBy, Integer annee, Integer mois, Integer jour,
                                 String region, String typeAgence, String produit,
                                 String productType, String societe, String societeId,
                                 String agence, Boolean cumule,
                                 String dateDebut, String dateFin) throws java.io.IOException {

    List<RapportLigneDTO> lignes = getRapportAgrege(groupBy, annee, mois, jour, region, typeAgence,
            produit, productType, societe, societeId, agence, cumule, dateDebut, dateFin);

    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    // BOM UTF-8 : nécessaire pour qu'Excel affiche correctement les accents
    // français à l'ouverture du CSV (sans ça, "Région" s'afficherait mal)
    out.write(0xEF); out.write(0xBB); out.write(0xBF);

    try (com.opencsv.CSVWriter writer = new com.opencsv.CSVWriter(
            new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8),
            ';', // séparateur point-virgule : plus fiable qu'une virgule pour Excel en français
            com.opencsv.CSVWriter.NO_QUOTE_CHARACTER,
            com.opencsv.CSVWriter.DEFAULT_ESCAPE_CHARACTER,
            com.opencsv.CSVWriter.DEFAULT_LINE_END)) {

        writer.writeNext(new String[]{
                "Libellé", "Nb transactions", "CA TTC", "CA HT",
                "Commission TTC", "Commission HT", "Reste TTC", "Reste HT"
        });

        for (RapportLigneDTO ligne : lignes) {
            writer.writeNext(new String[]{
                    ligne.getLibelle(),
                    String.valueOf(ligne.getNbTransactions()),
                    ligne.getCaTtc().toPlainString(),
                    ligne.getCaHt().toPlainString(),
                    ligne.getCommissionTtc().toPlainString(),
                    ligne.getCommissionHt().toPlainString(),
                    ligne.getResteTtc().toPlainString(),
                    ligne.getResteHt().toPlainString()
            });
        }
    }

    return out.toByteArray();
}

public byte[] genererExcelAgrege(String groupBy, Integer annee, Integer mois, Integer jour,
                                   String region, String typeAgence, String produit,
                                   String productType, String societe, String societeId,
                                   String agence, Boolean cumule,
                                   String dateDebut, String dateFin) throws java.io.IOException {

    List<RapportLigneDTO> lignes = getRapportAgrege(groupBy, annee, mois, jour, region, typeAgence,
            produit, productType, societe, societeId, agence, cumule, dateDebut, dateFin);

    try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
        org.apache.poi.ss.usermodel.Sheet feuille = workbook.createSheet("Rapport");

        // Style de l'en-tête : fond bleu marine, texte blanc, gras
        org.apache.poi.ss.usermodel.CellStyle styleEntete = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font policeEntete = workbook.createFont();
        policeEntete.setBold(true);
        policeEntete.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
        styleEntete.setFont(policeEntete);
        styleEntete.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new java.awt.Color(33, 30, 94), null));
        styleEntete.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

        String[] entetes = {"Libellé", "Nb transactions", "CA TTC", "CA HT", "Commission TTC", "Commission HT", "Reste TTC", "Reste HT"};
        org.apache.poi.ss.usermodel.Row ligneEntete = feuille.createRow(0);
        for (int i = 0; i < entetes.length; i++) {
            org.apache.poi.ss.usermodel.Cell cellule = ligneEntete.createCell(i);
            cellule.setCellValue(entetes[i]);
            cellule.setCellStyle(styleEntete);
        }

        // Style des montants : alignement à droite, 2 décimales
        org.apache.poi.ss.usermodel.CellStyle styleMontant = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.DataFormat format = workbook.createDataFormat();
        styleMontant.setDataFormat(format.getFormat("#,##0.00"));

        int numeroLigne = 1;
        for (RapportLigneDTO ligne : lignes) {
            org.apache.poi.ss.usermodel.Row row = feuille.createRow(numeroLigne++);
            row.createCell(0).setCellValue(ligne.getLibelle());
            row.createCell(1).setCellValue(ligne.getNbTransactions());

            int[] colonnesMontants = {2, 3, 4, 5, 6, 7};
            BigDecimal[] valeurs = {
                    ligne.getCaTtc(), ligne.getCaHt(), ligne.getCommissionTtc(),
                    ligne.getCommissionHt(), ligne.getResteTtc(), ligne.getResteHt()
            };
            for (int i = 0; i < colonnesMontants.length; i++) {
                org.apache.poi.ss.usermodel.Cell cellule = row.createCell(colonnesMontants[i]);
                cellule.setCellValue(valeurs[i].doubleValue());
                cellule.setCellStyle(styleMontant);
            }
        }

        // Ajuste automatiquement la largeur des colonnes au contenu
        for (int i = 0; i < entetes.length; i++) {
            feuille.autoSizeColumn(i);
        }

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        workbook.write(out);
        return out.toByteArray();
    }
}

private static final int LIMITE_EXPORT_DETAIL = 100_000;

public byte[] genererCsvDetail(Integer annee, Integer mois, Integer jour, String region, String typeAgence,
                                 String produit, String productType, String societe, String societeId,
                                 String dateDebut, String dateFin) throws java.io.IOException {

    RapportDetailPageDTO page = getRapportDetaille(annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, dateDebut, dateFin, 0, LIMITE_EXPORT_DETAIL);

    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    out.write(0xEF); out.write(0xBB); out.write(0xBF);

    try (com.opencsv.CSVWriter writer = new com.opencsv.CSVWriter(
            new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8),
            ';', com.opencsv.CSVWriter.NO_QUOTE_CHARACTER,
            com.opencsv.CSVWriter.DEFAULT_ESCAPE_CHARACTER, com.opencsv.CSVWriter.DEFAULT_LINE_END)) {

        writer.writeNext(new String[]{"sep=;"}, false);
        writer.writeNext(new String[]{
                "Date", "Agence", "Ville", "Responsable régional", "Type agence", "Société",
                "Produit", "National/International", "Référence", "CA TTC", "CA HT",
                "Commission TTC", "Commission HT", "Reste TTC", "Reste HT"
        });

        for (RapportDetailDTO l : page.getLignes()) {
            writer.writeNext(new String[]{
                    l.getDateJour().toString(), l.getAgenceNom(), l.getVille(), l.getRegion(),
                    l.getTypeAgence(), l.getCompanyName(), l.getProduit(), l.getProductType(),
                    l.getReferenceId(), l.getCaTtc().toPlainString(), l.getCaHt().toPlainString(),
                    l.getCommissionTtc().toPlainString(), l.getCommissionHt().toPlainString(),
                    l.getResteTtc().toPlainString(), l.getResteHt().toPlainString()
            });
        }
    }
    return out.toByteArray();
}

public byte[] genererExcelDetail(Integer annee, Integer mois, Integer jour, String region, String typeAgence,
                                   String produit, String productType, String societe, String societeId,
                                   String dateDebut, String dateFin) throws java.io.IOException {

    RapportDetailPageDTO page = getRapportDetaille(annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, dateDebut, dateFin, 0, LIMITE_EXPORT_DETAIL);

    try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
        org.apache.poi.ss.usermodel.Sheet feuille = workbook.createSheet("Rapport détaillé");

        org.apache.poi.ss.usermodel.CellStyle styleEntete = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font policeEntete = workbook.createFont();
        policeEntete.setBold(true);
        policeEntete.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
        styleEntete.setFont(policeEntete);
        styleEntete.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new java.awt.Color(33, 30, 94), null));
        styleEntete.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

        String[] entetes = {"Date", "Agence", "Ville", "Responsable régional", "Type agence", "Société",
                "Produit", "National/International", "Référence", "CA TTC", "CA HT",
                "Commission TTC", "Commission HT", "Reste TTC", "Reste HT"};
        org.apache.poi.ss.usermodel.Row ligneEntete = feuille.createRow(0);
        for (int i = 0; i < entetes.length; i++) {
            org.apache.poi.ss.usermodel.Cell c = ligneEntete.createCell(i);
            c.setCellValue(entetes[i]);
            c.setCellStyle(styleEntete);
        }

        int numeroLigne = 1;
        for (RapportDetailDTO l : page.getLignes()) {
            org.apache.poi.ss.usermodel.Row row = feuille.createRow(numeroLigne++);
            row.createCell(0).setCellValue(l.getDateJour().toString());
            row.createCell(1).setCellValue(l.getAgenceNom());
            row.createCell(2).setCellValue(l.getVille());
            row.createCell(3).setCellValue(l.getRegion());
            row.createCell(4).setCellValue(l.getTypeAgence());
            row.createCell(5).setCellValue(l.getCompanyName());
            row.createCell(6).setCellValue(l.getProduit());
            row.createCell(7).setCellValue(l.getProductType());
            row.createCell(8).setCellValue(l.getReferenceId());
            row.createCell(9).setCellValue(l.getCaTtc().doubleValue());
            row.createCell(10).setCellValue(l.getCaHt().doubleValue());
            row.createCell(11).setCellValue(l.getCommissionTtc().doubleValue());
            row.createCell(12).setCellValue(l.getCommissionHt().doubleValue());
            row.createCell(13).setCellValue(l.getResteTtc().doubleValue());
            row.createCell(14).setCellValue(l.getResteHt().doubleValue());
        }

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        workbook.write(out);
        return out.toByteArray();
    }
}



/**
 * Comparaison par type de produit entre deux périodes totalement libres
 * (année + mois chacune), en mode cumulé (depuis janvier) ou mois seul.
 * Généralise l'ancienne version qui supposait toujours N vs N-1 cumulé.
 */
private static final List<String> AXES_COMPARAISON_AUTORISES = List.of("product_type", "produit");

public List<ComparaisonProduitDTO> getComparaisonProduits(int anneeA, int moisA, int anneeB, int moisB,
                                                             boolean cumule, String region,
                                                             String groupBy, List<String> valeursSelectionnees) {

    String colonne = (groupBy != null && AXES_COMPARAISON_AUTORISES.contains(groupBy)) ? groupBy : "product_type";

    Map<String, Object[]> donneesA = getVolumesParProduit(anneeA, moisA, cumule, region, colonne, valeursSelectionnees);
    Map<String, Object[]> donneesB = getVolumesParProduit(anneeB, moisB, cumule, region, colonne, valeursSelectionnees);

    java.util.Set<String> tousLesElements = new java.util.TreeSet<>();
    tousLesElements.addAll(donneesA.keySet());
    tousLesElements.addAll(donneesB.keySet());

    List<ComparaisonProduitDTO> resultat = new ArrayList<>();
    for (String element : tousLesElements) {
        Object[] a = donneesA.getOrDefault(element, new Object[]{0L, BigDecimal.ZERO, BigDecimal.ZERO, 0L});
        Object[] b = donneesB.getOrDefault(element, new Object[]{0L, BigDecimal.ZERO, BigDecimal.ZERO, 0L});

        resultat.add(new ComparaisonProduitDTO(
                element,
                (Long) a[0], (BigDecimal) a[1], (BigDecimal) a[2], (Long) a[3],
                (Long) b[0], (BigDecimal) b[1], (BigDecimal) b[2], (Long) b[3]
        ));
    }

    resultat.sort((x, y) -> y.getVolumeN().compareTo(x.getVolumeN()));
    return resultat;
}

private static final String[] MOIS_LABELS = {
        "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
};

private String libellePeriode(int annee, int mois, boolean cumule) {
    String moisLabel = MOIS_LABELS[mois - 1];
    return cumule ? "Cumul jusqu'à " + moisLabel + " " + annee : moisLabel + " " + annee;
}

private String formaterEvolutionPct(Double valeur) {
    if (valeur == null) return "—";
    String signe = valeur >= 0 ? "+" : "";
    return signe + String.format(java.util.Locale.US, "%.1f%%", valeur);
}

public byte[] genererExcelComparaison(int anneeA, int moisA, int anneeB, int moisB,
                                      boolean cumule, String region, String groupBy,
                                      List<String> produits) throws java.io.IOException {
    List<ComparaisonProduitDTO> lignes = getComparaisonProduits(
            anneeA, moisA, anneeB, moisB, cumule, region, groupBy, produits);

    String libelleAxe = "produit".equals(groupBy) ? "Produit" : "Type de produit";
    String periodeA = libellePeriode(anneeA, moisA, cumule);
    String periodeB = libellePeriode(anneeB, moisB, cumule);

    try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
        org.apache.poi.ss.usermodel.Sheet feuille = workbook.createSheet("Comparaison");

        org.apache.poi.ss.usermodel.CellStyle styleEntete = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font policeEntete = workbook.createFont();
        policeEntete.setBold(true);
        policeEntete.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
        styleEntete.setFont(policeEntete);
        styleEntete.setFillForegroundColor(
                new org.apache.poi.xssf.usermodel.XSSFColor(new java.awt.Color(33, 30, 94), null));
        styleEntete.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

        org.apache.poi.ss.usermodel.CellStyle styleMontant = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.DataFormat format = workbook.createDataFormat();
        styleMontant.setDataFormat(format.getFormat("#,##0"));

        org.apache.poi.ss.usermodel.Row titre = feuille.createRow(0);
        titre.createCell(0).setCellValue(periodeA + " vs " + periodeB);

        String[] entetes = {
                libelleAxe,
                "Trx " + periodeA, "Volume " + periodeA, "CA HT " + periodeA, "Pts vente " + periodeA,
                "Trx " + periodeB, "Volume " + periodeB, "CA HT " + periodeB, "Pts vente " + periodeB,
                "Évol. Trx", "Évol. Volume", "Évol. CA HT"
        };
        org.apache.poi.ss.usermodel.Row ligneEntete = feuille.createRow(2);
        for (int i = 0; i < entetes.length; i++) {
            org.apache.poi.ss.usermodel.Cell cellule = ligneEntete.createCell(i);
            cellule.setCellValue(entetes[i]);
            cellule.setCellStyle(styleEntete);
        }

        long totalTrxA = 0, totalTrxB = 0, totalPtsA = 0, totalPtsB = 0;
        BigDecimal totalVolumeA = BigDecimal.ZERO, totalVolumeB = BigDecimal.ZERO;
        BigDecimal totalCaHtA = BigDecimal.ZERO, totalCaHtB = BigDecimal.ZERO;

        int numeroLigne = 3;
        for (ComparaisonProduitDTO l : lignes) {
            org.apache.poi.ss.usermodel.Row row = feuille.createRow(numeroLigne++);
            row.createCell(0).setCellValue(l.getProduit());

            row.createCell(1).setCellValue(l.getNbTransactionsN1());
            setMontantCell(row.createCell(2), l.getVolumeN1(), styleMontant);
            setMontantCell(row.createCell(3), l.getCaHtN1(), styleMontant);
            row.createCell(4).setCellValue(l.getNbPointsVenteN1());

            row.createCell(5).setCellValue(l.getNbTransactionsN());
            setMontantCell(row.createCell(6), l.getVolumeN(), styleMontant);
            setMontantCell(row.createCell(7), l.getCaHtN(), styleMontant);
            row.createCell(8).setCellValue(l.getNbPointsVenteN());

            row.createCell(9).setCellValue(formaterEvolutionPct(l.getEvolutionTransactionsPct()));
            row.createCell(10).setCellValue(formaterEvolutionPct(l.getEvolutionVolumePct()));
            row.createCell(11).setCellValue(formaterEvolutionPct(l.getEvolutionCaHtPct()));

            totalTrxA += l.getNbTransactionsN1() != null ? l.getNbTransactionsN1() : 0;
            totalTrxB += l.getNbTransactionsN() != null ? l.getNbTransactionsN() : 0;
            totalPtsA += l.getNbPointsVenteN1() != null ? l.getNbPointsVenteN1() : 0;
            totalPtsB += l.getNbPointsVenteN() != null ? l.getNbPointsVenteN() : 0;
            totalVolumeA = totalVolumeA.add(l.getVolumeN1() != null ? l.getVolumeN1() : BigDecimal.ZERO);
            totalVolumeB = totalVolumeB.add(l.getVolumeN() != null ? l.getVolumeN() : BigDecimal.ZERO);
            totalCaHtA = totalCaHtA.add(l.getCaHtN1() != null ? l.getCaHtN1() : BigDecimal.ZERO);
            totalCaHtB = totalCaHtB.add(l.getCaHtN() != null ? l.getCaHtN() : BigDecimal.ZERO);
        }

        org.apache.poi.ss.usermodel.Row total = feuille.createRow(numeroLigne);
        total.createCell(0).setCellValue("TOTAL");
        total.createCell(1).setCellValue(totalTrxA);
        setMontantCell(total.createCell(2), totalVolumeA, styleMontant);
        setMontantCell(total.createCell(3), totalCaHtA, styleMontant);
        total.createCell(4).setCellValue(totalPtsA);
        total.createCell(5).setCellValue(totalTrxB);
        setMontantCell(total.createCell(6), totalVolumeB, styleMontant);
        setMontantCell(total.createCell(7), totalCaHtB, styleMontant);
        total.createCell(8).setCellValue(totalPtsB);
        total.createCell(9).setCellValue("—");
        total.createCell(10).setCellValue("—");
        total.createCell(11).setCellValue("—");

        for (int i = 0; i < entetes.length; i++) {
            feuille.autoSizeColumn(i);
        }

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        workbook.write(out);
        return out.toByteArray();
    }
}

private void setMontantCell(org.apache.poi.ss.usermodel.Cell cellule, BigDecimal valeur,
                            org.apache.poi.ss.usermodel.CellStyle styleMontant) {
    if (valeur != null) {
        cellule.setCellValue(valeur.doubleValue());
        cellule.setCellStyle(styleMontant);
    } else {
        cellule.setCellValue(0);
        cellule.setCellStyle(styleMontant);
    }
}

private Map<String, Object[]> getVolumesParProduit(int annee, int mois, boolean cumule, String region,
                                                      String colonne, List<String> valeursSelectionnees) {
    java.time.LocalDate dateDebut = cumule ? java.time.LocalDate.of(annee, 1, 1) : java.time.LocalDate.of(annee, mois, 1);
    java.time.LocalDate dateFin = java.time.LocalDate.of(annee, mois, 1)
            .with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());

    StringBuilder sql = new StringBuilder("""
        SELECT
            %s AS libelle,
            COUNT(DISTINCT reference_id)   AS nb_transactions,
            COALESCE(SUM(amount_mad), 0)   AS volume,
            COALESCE(SUM(ca_ht), 0)        AS ca_ht,
            COUNT(DISTINCT shop_id)        AS nb_points_vente
        FROM t_ca_transactions
        WHERE date_jour BETWEEN :dateDebut AND :dateFin
        """.formatted(colonne));

    if (region != null && !region.isBlank()) {
        sql.append(" AND region = :region ");
    }
    boolean filtreValeurs = valeursSelectionnees != null && !valeursSelectionnees.isEmpty();
    if (filtreValeurs) {
        sql.append(" AND ").append(colonne).append(" IN (:valeurs) ");
    }
    sql.append(" GROUP BY ").append(colonne);

    Query query = entityManager.createNativeQuery(sql.toString());
    query.setParameter("dateDebut", dateDebut);
    query.setParameter("dateFin", dateFin);
    if (region != null && !region.isBlank()) {
        query.setParameter("region", region);
    }
    if (filtreValeurs) {
        query.setParameter("valeurs", valeursSelectionnees);
    }

    @SuppressWarnings("unchecked")
    List<Object[]> resultats = query.getResultList();

    Map<String, Object[]> map = new java.util.HashMap<>();
    for (Object[] r : resultats) {
        map.put((String) r[0], new Object[]{
                ((Number) r[1]).longValue(),
                (BigDecimal) r[2],
                (BigDecimal) r[3],
                ((Number) r[4]).longValue()
        });
    }
    return map;
}

private static final int LIMITE_EXPORT_DETAIL_PDV = 100_000;

private static final String DETAIL_PDV_FROM = """
    FROM t_ca_transactions t
    LEFT JOIN vw_dim_agence d ON t.Shop_id = d.point_vente_id
    WHERE t.date_jour BETWEEN :dateDebut AND :dateFin
    """;

private static final String DETAIL_PDV_COMMISSION_JOIN = """
    FROM t_ca_transactions t
    LEFT JOIN commission_table_dp cdp ON t.Reference_ID = cdp.Reference_ID
    LEFT JOIN commission_table c ON t.Reference_ID = c.Reference_ID
    WHERE t.date_jour BETWEEN :dateDebut AND :dateFin
    """;
private static final int TIMEOUT_REQUETE_DETAIL_SEC = 120;

private static final String COL_COMMISSION_SHOP_EXPR =
        "(COALESCE(cdp.Commission_Shop_HT, c.Commission_Shop_HT, 0)"
                + " + COALESCE(cdp.CMS_TOTAL_Ratt_AP_HT, c.CMS_TOTAL_Ratt_AP_HT, 0))";

private static final List<String> FLAGS_COMMISSION_DEFAUT = List.of(
        "FR-M", "Siege", "Box Transféré", "PR", "Autres", "FR", "AP", "AD", "Partenaire", "Box"
);

private int resolveAnneeExercice(String exercice) {
    int anneeCourante = LocalDate.now().getYear();
    if (exercice == null || exercice.isBlank() || "A".equalsIgnoreCase(exercice)) {
        return anneeCourante;
    }
    if ("A_M1".equalsIgnoreCase(exercice) || "A-1".equalsIgnoreCase(exercice)) {
        return anneeCourante - 1;
    }
    throw new IllegalArgumentException("Exercice non reconnu : " + exercice);
}

private void validerPeriodeDansExercice(LocalDate debut, LocalDate fin, int anneeExercice) {
    if (debut.getYear() != anneeExercice || fin.getYear() != anneeExercice) {
        throw new IllegalArgumentException(
                "Les dates doivent rester dans l'exercice " + anneeExercice + ".");
    }
}

public FiltresDetailDisponiblesDTO getFiltresDetailDisponibles(List<String> productTypesFilter, String exercice) {
    int anneeExercice = resolveAnneeExercice(exercice);
    List<String> companyIds = distinctTransactions("Company_ID", anneeExercice);
    List<String> shopIds = distinctTransactions("Shop_id", anneeExercice);
    List<String> companyNames = distinctTransactions("Company_Name", anneeExercice);
    List<String> shopNames = distinctTransactions("agence_nom", anneeExercice);
    List<String> productTypes = distinctTransactions("product_type", anneeExercice);
    List<String> produits = listerProduitsDetail(productTypesFilter, anneeExercice);

    return new FiltresDetailDisponiblesDTO(companyIds, shopIds, companyNames, shopNames, produits, productTypes,
            listerPrivateData1(), listerPrivateData4());
}

private List<String> distinctTransactions(String colonne, int anneeExercice) {
    return nativeQueryAsStrings(
            "SELECT DISTINCT " + colonne + " FROM t_ca_transactions WHERE " + colonne
                    + " IS NOT NULL AND annee = " + anneeExercice + " ORDER BY " + colonne);
}

private List<String> listerPrivateData1() {
    List<String> values = mergeDistinct(
            nativeQueryAsStrings(
                    "SELECT DISTINCT PRIVATE_DATA_1 FROM commission_table WHERE PRIVATE_DATA_1 IS NOT NULL ORDER BY PRIVATE_DATA_1"),
            nativeQueryAsStrings(
                    "SELECT DISTINCT PRIVATE_DATA_1 FROM commission_table_dp WHERE PRIVATE_DATA_1 IS NOT NULL ORDER BY PRIVATE_DATA_1")
    );
    return values.isEmpty() ? new java.util.ArrayList<>(FLAGS_COMMISSION_DEFAUT) : values;
}

private List<String> listerPrivateData4() {
    return mergeDistinct(
            nativeQueryAsStringsLimite(
                    "SELECT DISTINCT PRIVATE_DATA_4 FROM commission_table WHERE PRIVATE_DATA_4 IS NOT NULL ORDER BY PRIVATE_DATA_4 DESC",
                    300),
            nativeQueryAsStringsLimite(
                    "SELECT DISTINCT PRIVATE_DATA_4 FROM commission_table_dp WHERE PRIVATE_DATA_4 IS NOT NULL ORDER BY PRIVATE_DATA_4 DESC",
                    300)
    );
}

private List<String> listerProduitsDetail(List<String> productTypesFilter, int anneeExercice) {
    StringBuilder sqlTable = new StringBuilder(
            "SELECT DISTINCT produit FROM t_ca_transactions WHERE produit IS NOT NULL AND annee = ")
            .append(anneeExercice);
    if (productTypesFilter != null && !productTypesFilter.isEmpty()) {
        sqlTable.append(" AND product_type IN (:productTypesFilter)");
    }
    sqlTable.append(" ORDER BY produit");

    Query queryTable = entityManager.createNativeQuery(sqlTable.toString());
    if (productTypesFilter != null && !productTypesFilter.isEmpty()) {
        queryTable.setParameter("productTypesFilter", productTypesFilter);
    }
    return mapRowsToStrings(queryTable.getResultList());
}

public DetailPdvPageDTO getDetailPdv(String dateDebut, String dateFin,
                                     List<String> companyIds, List<String> shopIds,
                                     List<String> companyNames, List<String> shopNames,
                                     List<String> produits, List<String> productTypes,
                                     List<String> flags, List<String> datesTrs,
                                     String exercice, int page, int taillePage) {
    int anneeExercice = resolveAnneeExercice(exercice);
    LocalDate[] periode = validerPeriodeObligatoire(dateDebut, dateFin, anneeExercice);
    boolean filtreProduits = produits != null && !produits.isEmpty();
    boolean filtreTypes = productTypes != null && !productTypes.isEmpty();
    boolean colonneProduit = filtreProduits;
    boolean colonneTypeProduit = filtreTypes && !filtreProduits;
    boolean afficherTotaux = filtreProduits || filtreTypes;

    StringBuilder filtresSql = new StringBuilder();
    appendDetailFiltresCommuns(filtresSql, companyIds, shopIds, companyNames, shopNames,
            produits, productTypes, flags, datesTrs);
    String whereExtra = filtresSql.toString();

    DetailPdvTotauxDTO totaux = afficherTotaux
            ? calculerTotauxDetailPdv(whereExtra, periode[0], periode[1], companyIds, shopIds,
                    companyNames, shopNames, produits, productTypes, flags, datesTrs, anneeExercice)
            : null;

    String colonnesService = "";
    String groupBy;
    if (filtreProduits) {
        colonnesService = """
            t.produit AS produit,
            """;
        groupBy = "t.Shop_id, t.produit";
    } else if (filtreTypes) {
        colonnesService = """
            t.product_type AS product_type,
            """;
        groupBy = "t.Shop_id, t.product_type";
    } else {
        groupBy = "t.Shop_id";
    }

    String dataSelect = """
        SELECT
            t.Shop_id,
            MAX(t.Company_ID) AS company_id,
            MAX(COALESCE(d.nom, t.agence_nom)) AS shop_name,
            MAX(t.Company_Name) AS company_name,
            MAX(COALESCE(d.type_agence, t.type_agence)) AS shop_type,
            MAX(COALESCE(d.statut, 'Non renseigné')) AS shop_statut,
            MAX(COALESCE(d.region, t.region)) AS regional,
            """ + colonnesService + """
            COUNT(DISTINCT t.Reference_ID) AS nbr_trx,
            COALESCE(SUM(t.amount_mad), 0) AS flux,
            COALESCE(SUM(t.ca_ht), 0) AS ca_ht,
            COALESCE(SUM(t.ca_ttc), 0) AS ca_ttc
        """ + DETAIL_PDV_FROM + whereExtra;

    String groupOrder = " GROUP BY " + groupBy + " ORDER BY ca_ttc DESC ";
    String countSql = "SELECT COUNT(*) FROM (SELECT " + groupBy + " " + DETAIL_PDV_FROM + whereExtra
            + " GROUP BY " + groupBy + ") sub";

    Query countQuery = entityManager.createNativeQuery(countSql);
    countQuery.setParameter("dateDebut", periode[0]);
    countQuery.setParameter("dateFin", periode[1]);
    appliquerParametresDetail(countQuery, companyIds, shopIds, companyNames, shopNames, produits, productTypes,
            flags, datesTrs, anneeExercice);
    appliquerTimeoutQuery(countQuery);
    long total = ((Number) countQuery.getSingleResult()).longValue();

    String dataSql = dataSelect + groupOrder + " LIMIT :limit OFFSET :offset";
    Query dataQuery = entityManager.createNativeQuery(dataSql);
    dataQuery.setParameter("dateDebut", periode[0]);
    dataQuery.setParameter("dateFin", periode[1]);
    appliquerParametresDetail(dataQuery, companyIds, shopIds, companyNames, shopNames, produits, productTypes,
            flags, datesTrs, anneeExercice);
    appliquerTimeoutQuery(dataQuery);
    dataQuery.setParameter("limit", taillePage);
    dataQuery.setParameter("offset", (long) page * taillePage);

    @SuppressWarnings("unchecked")
    List<Object[]> resultats = dataQuery.getResultList();
    List<DetailPdvDTO> lignes = resultats.stream()
            .map(r -> mapperLigneDetailPdv(r, colonneProduit, colonneTypeProduit))
            .collect(Collectors.toList());

    return new DetailPdvPageDTO(lignes, total, page, taillePage, colonneTypeProduit, colonneProduit, totaux);
}

public DetailGlobalPageDTO getDetailGlobal(String dateDebut, String dateFin,
                                           List<String> companyIds, List<String> shopIds,
                                           List<String> companyNames, List<String> shopNames,
                                           List<String> produits, List<String> productTypes,
                                           List<String> flags, List<String> datesTrs,
                                           String exercice, int page, int taillePage) {
    int anneeExercice = resolveAnneeExercice(exercice);
    DetailPdvPageDTO basePage = getDetailPdv(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, page, taillePage);

    LocalDate[] periode = validerPeriodeObligatoire(dateDebut, dateFin, anneeExercice);
    List<String> moisColonnes = listerMoisCodes(periode[0], periode[1]);

    if (basePage.getLignes().isEmpty()) {
        return new DetailGlobalPageDTO(List.of(), moisColonnes, basePage.getTotalLignes(),
                basePage.getPage(), basePage.getTaillePage(),
                basePage.isColonneTypeProduit(), basePage.isColonneProduit(),
                null, basePage.getTotaux(), List.of());
    }

    boolean filtreProduits = produits != null && !produits.isEmpty();
    boolean filtreTypes = productTypes != null && !productTypes.isEmpty();
    boolean colonneProduit = filtreProduits;
    boolean colonneTypeProduit = filtreTypes && !filtreProduits;
    boolean afficherTotaux = filtreProduits || filtreTypes;

    StringBuilder filtresSql = new StringBuilder();
    appendDetailFiltresCommuns(filtresSql, companyIds, shopIds, companyNames, shopNames,
            produits, productTypes, flags, datesTrs);
    String whereExtra = filtresSql.toString();

    StringBuilder filtresPageSql = new StringBuilder(whereExtra);
    List<String> shopIdsPage = basePage.getLignes().stream()
            .map(DetailPdvDTO::getShopId)
            .filter(id -> id != null && !id.isBlank())
            .distinct()
            .collect(Collectors.toList());
    if (!shopIdsPage.isEmpty()) {
        filtresPageSql.append(" AND t.Shop_id IN (:shopIdsPage) ");
    }
    String whereExtraPage = filtresPageSql.toString();

    String groupBy;
    String colonnesServiceMois = "";
    if (filtreProduits) {
        colonnesServiceMois = "t.produit, ";
        groupBy = "t.Shop_id, t.produit";
    } else if (filtreTypes) {
        colonnesServiceMois = "t.product_type, ";
        groupBy = "t.Shop_id, t.product_type";
    } else {
        groupBy = "t.Shop_id";
    }

    String monthlyCaSql = "SELECT t.Shop_id, " + colonnesServiceMois
            + "t.annee, t.mois, COALESCE(SUM(t.ca_ht), 0) AS ca_ht "
            + DETAIL_PDV_FROM + whereExtraPage
            + " GROUP BY " + groupBy + ", t.annee, t.mois";

    String monthlyCommissionSql = "SELECT t.Shop_id, " + colonnesServiceMois
            + "t.annee, t.mois, COALESCE(SUM(" + COL_COMMISSION_SHOP_EXPR + "), 0) AS commission_shop "
            + DETAIL_PDV_COMMISSION_JOIN + whereExtraPage
            + " GROUP BY " + groupBy + ", t.annee, t.mois";

    Map<String, Map<String, DetailGlobalMoisDTO>> moisParLigne = new HashMap<>();
    if (!shopIdsPage.isEmpty()) {
        Query monthlyCaQuery = entityManager.createNativeQuery(monthlyCaSql);
        monthlyCaQuery.setParameter("dateDebut", periode[0]);
        monthlyCaQuery.setParameter("dateFin", periode[1]);
        monthlyCaQuery.setParameter("shopIdsPage", shopIdsPage);
        appliquerParametresDetail(monthlyCaQuery, companyIds, shopIds, companyNames, shopNames, produits,
                productTypes, flags, datesTrs, anneeExercice);
        appliquerTimeoutQuery(monthlyCaQuery);

        @SuppressWarnings("unchecked")
        List<Object[]> monthlyCaRows = monthlyCaQuery.getResultList();
        for (Object[] row : monthlyCaRows) {
            insererMoisGlobalCa(row, colonneProduit, colonneTypeProduit, moisParLigne);
        }

        Query monthlyCommissionQuery = entityManager.createNativeQuery(monthlyCommissionSql);
        monthlyCommissionQuery.setParameter("dateDebut", periode[0]);
        monthlyCommissionQuery.setParameter("dateFin", periode[1]);
        monthlyCommissionQuery.setParameter("shopIdsPage", shopIdsPage);
        appliquerParametresDetail(monthlyCommissionQuery, companyIds, shopIds, companyNames, shopNames, produits,
                productTypes, flags, datesTrs, anneeExercice);
        appliquerTimeoutQuery(monthlyCommissionQuery);

        @SuppressWarnings("unchecked")
        List<Object[]> monthlyCommissionRows = monthlyCommissionQuery.getResultList();
        for (Object[] row : monthlyCommissionRows) {
            insererMoisGlobalCommission(row, colonneProduit, colonneTypeProduit, moisParLigne);
        }
    }

    BigDecimal zero = BigDecimal.ZERO;

    List<DetailGlobalLigneDTO> globalLignes = new ArrayList<>();
    for (DetailPdvDTO ligne : basePage.getLignes()) {
        String cle = cleLigneDetail(ligne.getShopId(), ligne.getProduit(), ligne.getProductType(),
                colonneProduit, colonneTypeProduit);
        Map<String, DetailGlobalMoisDTO> moisMap = moisParLigne.getOrDefault(cle, Map.of());

        List<DetailGlobalMoisDTO> moisList = new ArrayList<>();
        BigDecimal rowCaHt = zero;
        BigDecimal rowCommission = zero;
        BigDecimal rowReste = zero;

        for (String code : moisColonnes) {
            DetailGlobalMoisDTO mois = moisMap.get(code);
            if (mois == null) {
                mois = new DetailGlobalMoisDTO(code, libelleMois(code), zero, zero, zero);
            }
            moisList.add(mois);
            rowCaHt = rowCaHt.add(mois.getCaHt());
            rowCommission = rowCommission.add(mois.getCommissionShop());
            rowReste = rowReste.add(mois.getReste());
        }

        DetailGlobalMoisDTO totalLigne = new DetailGlobalMoisDTO("total", "Total", rowCaHt, rowCommission, rowReste);
        globalLignes.add(new DetailGlobalLigneDTO(
                ligne.getCompanyId(), ligne.getShopName(), ligne.getCompanyName(), ligne.getShopId(),
                ligne.getShopType(), ligne.getShopStatut(), ligne.getRegional(),
                ligne.getProduit(), ligne.getProductType(),
                ligne.getNbrTrx(), ligne.getFlux(), ligne.getCaHt(), ligne.getCaTtc(),
                moisList, totalLigne));
    }

    List<DetailGlobalMoisDTO> totauxParMois = afficherTotaux
            ? calculerTotauxMoisGlobal(whereExtra, periode[0], periode[1], companyIds, shopIds,
                    companyNames, shopNames, produits, productTypes, flags, datesTrs, moisColonnes, anneeExercice)
            : List.of();

    DetailGlobalMoisDTO totauxMois = null;
    if (afficherTotaux && !totauxParMois.isEmpty()) {
        BigDecimal totauxCaHt = zero;
        BigDecimal totauxCommission = zero;
        BigDecimal totauxReste = zero;
        for (DetailGlobalMoisDTO m : totauxParMois) {
            totauxCaHt = totauxCaHt.add(m.getCaHt());
            totauxCommission = totauxCommission.add(m.getCommissionShop());
            totauxReste = totauxReste.add(m.getReste());
        }
        totauxMois = new DetailGlobalMoisDTO("total", "Total", totauxCaHt, totauxCommission, totauxReste);
    }

    return new DetailGlobalPageDTO(globalLignes, moisColonnes, basePage.getTotalLignes(),
            basePage.getPage(), basePage.getTaillePage(),
            basePage.isColonneTypeProduit(), basePage.isColonneProduit(),
            totauxMois, basePage.getTotaux(), totauxParMois);
}

private List<DetailGlobalMoisDTO> calculerTotauxMoisGlobal(String whereExtra, LocalDate dateDebut,
                                                             LocalDate dateFin,
                                                             List<String> companyIds, List<String> shopIds,
                                                             List<String> companyNames, List<String> shopNames,
                                                             List<String> produits, List<String> productTypes,
                                                             List<String> flags, List<String> datesTrs,
                                                             List<String> moisColonnes, int anneeExercice) {
    String sqlCa = "SELECT t.annee, t.mois, COALESCE(SUM(t.ca_ht), 0) AS ca_ht "
            + DETAIL_PDV_FROM + whereExtra + " GROUP BY t.annee, t.mois";
    String sqlCommission = "SELECT t.annee, t.mois, COALESCE(SUM(" + COL_COMMISSION_SHOP_EXPR
            + "), 0) AS commission_shop " + DETAIL_PDV_COMMISSION_JOIN + whereExtra
            + " GROUP BY t.annee, t.mois";

    Query queryCa = entityManager.createNativeQuery(sqlCa);
    queryCa.setParameter("dateDebut", dateDebut);
    queryCa.setParameter("dateFin", dateFin);
    appliquerParametresDetail(queryCa, companyIds, shopIds, companyNames, shopNames, produits,
            productTypes, flags, datesTrs, anneeExercice);
    appliquerTimeoutQuery(queryCa);

    Query queryCommission = entityManager.createNativeQuery(sqlCommission);
    queryCommission.setParameter("dateDebut", dateDebut);
    queryCommission.setParameter("dateFin", dateFin);
    appliquerParametresDetail(queryCommission, companyIds, shopIds, companyNames, shopNames, produits,
            productTypes, flags, datesTrs, anneeExercice);
    appliquerTimeoutQuery(queryCommission);

    @SuppressWarnings("unchecked")
    List<Object[]> rowsCa = queryCa.getResultList();
    @SuppressWarnings("unchecked")
    List<Object[]> rowsCommission = queryCommission.getResultList();

    Map<String, BigDecimal> caParMois = new HashMap<>();
    for (Object[] r : rowsCa) {
        String code = String.format("%04d-%02d", ((Number) r[0]).intValue(), ((Number) r[1]).intValue());
        caParMois.put(code, (BigDecimal) r[2]);
    }
    Map<String, BigDecimal> commissionParMois = new HashMap<>();
    for (Object[] r : rowsCommission) {
        String code = String.format("%04d-%02d", ((Number) r[0]).intValue(), ((Number) r[1]).intValue());
        commissionParMois.put(code, (BigDecimal) r[2]);
    }

    BigDecimal zero = BigDecimal.ZERO;
    List<DetailGlobalMoisDTO> result = new ArrayList<>();
    for (String code : moisColonnes) {
        BigDecimal caHt = caParMois.getOrDefault(code, zero);
        BigDecimal commissionShop = commissionParMois.getOrDefault(code, zero);
        result.add(new DetailGlobalMoisDTO(code, libelleMois(code), caHt, commissionShop,
                caHt.subtract(commissionShop)));
    }
    return result;
}

private void insererMoisGlobalCa(Object[] r, boolean colonneProduit, boolean colonneTypeProduit,
                               Map<String, Map<String, DetailGlobalMoisDTO>> moisParLigne) {
    String shopId = objectToString(r[0]);
    int idx = 1;
    String produit = null;
    String productType = null;
    if (colonneProduit) {
        produit = objectToString(r[idx++]);
    } else if (colonneTypeProduit) {
        productType = objectToString(r[idx++]);
    }
    int annee = ((Number) r[idx++]).intValue();
    int mois = ((Number) r[idx++]).intValue();
    BigDecimal caHt = (BigDecimal) r[idx];
    String code = String.format("%04d-%02d", annee, mois);
    String cle = cleLigneDetail(shopId, produit, productType, colonneProduit, colonneTypeProduit);
    Map<String, DetailGlobalMoisDTO> moisMap = moisParLigne.computeIfAbsent(cle, k -> new HashMap<>());
    DetailGlobalMoisDTO existant = moisMap.get(code);
    if (existant == null) {
        moisMap.put(code, new DetailGlobalMoisDTO(code, libelleMois(code), caHt, BigDecimal.ZERO,
                caHt));
    } else {
        BigDecimal nouveauCa = existant.getCaHt().add(caHt);
        moisMap.put(code, new DetailGlobalMoisDTO(code, libelleMois(code), nouveauCa,
                existant.getCommissionShop(), nouveauCa.subtract(existant.getCommissionShop())));
    }
}

private void insererMoisGlobalCommission(Object[] r, boolean colonneProduit, boolean colonneTypeProduit,
                                         Map<String, Map<String, DetailGlobalMoisDTO>> moisParLigne) {
    String shopId = objectToString(r[0]);
    int idx = 1;
    String produit = null;
    String productType = null;
    if (colonneProduit) {
        produit = objectToString(r[idx++]);
    } else if (colonneTypeProduit) {
        productType = objectToString(r[idx++]);
    }
    int annee = ((Number) r[idx++]).intValue();
    int mois = ((Number) r[idx++]).intValue();
    BigDecimal commissionShop = (BigDecimal) r[idx];
    String code = String.format("%04d-%02d", annee, mois);
    String cle = cleLigneDetail(shopId, produit, productType, colonneProduit, colonneTypeProduit);
    Map<String, DetailGlobalMoisDTO> moisMap = moisParLigne.computeIfAbsent(cle, k -> new HashMap<>());
    DetailGlobalMoisDTO existant = moisMap.get(code);
    if (existant == null) {
        moisMap.put(code, new DetailGlobalMoisDTO(code, libelleMois(code), BigDecimal.ZERO,
                commissionShop, BigDecimal.ZERO.subtract(commissionShop)));
    } else {
        BigDecimal nouveauCommission = existant.getCommissionShop().add(commissionShop);
        moisMap.put(code, new DetailGlobalMoisDTO(code, libelleMois(code), existant.getCaHt(),
                nouveauCommission, existant.getCaHt().subtract(nouveauCommission)));
    }
}

private String cleLigneDetail(String shopId, String produit, String productType,
                              boolean colonneProduit, boolean colonneTypeProduit) {
    StringBuilder cle = new StringBuilder(shopId != null ? shopId : "");
    if (colonneProduit) {
        cle.append("|").append(produit != null ? produit : "");
    } else if (colonneTypeProduit) {
        cle.append("|").append(productType != null ? productType : "");
    }
    return cle.toString();
}

private List<String> listerMoisCodes(LocalDate debut, LocalDate fin) {
    List<String> codes = new ArrayList<>();
    LocalDate cursor = debut.withDayOfMonth(1);
    LocalDate finMois = fin.withDayOfMonth(1);
    while (!cursor.isAfter(finMois)) {
        codes.add(String.format("%04d-%02d", cursor.getYear(), cursor.getMonthValue()));
        cursor = cursor.plusMonths(1);
    }
    return codes;
}

private String libelleMois(String code) {
    String[] parts = code.split("-");
    return parts[1] + "/" + parts[0];
}

private DetailPdvDTO mapperLigneDetailPdv(Object[] r, boolean colonneProduit, boolean colonneTypeProduit) {
    String produit = null;
    String productType = null;
    int idx = 7;
    if (colonneProduit) {
        produit = objectToString(r[idx++]);
    } else if (colonneTypeProduit) {
        productType = objectToString(r[idx++]);
    }
    return new DetailPdvDTO(
            objectToString(r[1]), objectToString(r[2]), objectToString(r[3]), objectToString(r[0]),
            objectToString(r[4]), objectToString(r[5]), objectToString(r[6]),
            produit, productType,
            ((Number) r[idx]).longValue(),
            (BigDecimal) r[idx + 1], (BigDecimal) r[idx + 2], (BigDecimal) r[idx + 3]
    );
}

private DetailPdvTotauxDTO calculerTotauxDetailPdv(String whereExtra, LocalDate dateDebut, LocalDate dateFin,
                                                     List<String> companyIds, List<String> shopIds,
                                                     List<String> companyNames, List<String> shopNames,
                                                     List<String> produits, List<String> productTypes,
                                                     List<String> flags, List<String> datesTrs,
                                                     int anneeExercice) {
    String sql = """
        SELECT
            COUNT(DISTINCT t.Reference_ID) AS nbr_trx,
            COALESCE(SUM(t.amount_mad), 0) AS flux,
            COALESCE(SUM(t.ca_ht), 0) AS ca_ht,
            COALESCE(SUM(t.ca_ttc), 0) AS ca_ttc
        """ + DETAIL_PDV_FROM + whereExtra;

    Query query = entityManager.createNativeQuery(sql);
    query.setParameter("dateDebut", dateDebut);
    query.setParameter("dateFin", dateFin);
    appliquerParametresDetail(query, companyIds, shopIds, companyNames, shopNames, produits, productTypes,
            flags, datesTrs, anneeExercice);
    appliquerTimeoutQuery(query);

    Object[] r = (Object[]) query.getSingleResult();
    return new DetailPdvTotauxDTO(
            ((Number) r[0]).longValue(),
            (BigDecimal) r[1], (BigDecimal) r[2], (BigDecimal) r[3]
    );
}

public byte[] genererCsvDetailPdv(String dateDebut, String dateFin,
                                  List<String> companyIds, List<String> shopIds,
                                  List<String> companyNames, List<String> shopNames,
                                  List<String> produits, List<String> productTypes,
                                  List<String> flags, List<String> datesTrs,
                                  String exercice) throws java.io.IOException {
    DetailPdvPageDTO page = getDetailPdv(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, 0, LIMITE_EXPORT_DETAIL_PDV);

    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    out.write(0xEF); out.write(0xBB); out.write(0xBF);

    try (com.opencsv.CSVWriter writer = new com.opencsv.CSVWriter(
            new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8),
            ';', com.opencsv.CSVWriter.NO_QUOTE_CHARACTER,
            com.opencsv.CSVWriter.DEFAULT_ESCAPE_CHARACTER, com.opencsv.CSVWriter.DEFAULT_LINE_END)) {

        writer.writeNext(new String[]{"sep=;"}, false);
        String[] entetes = entetesExportDetailPdv(page);
        writer.writeNext(entetes);
        for (DetailPdvDTO l : page.getLignes()) {
            writer.writeNext(ligneExportDetailPdv(l, page));
        }
        DetailPdvTotauxDTO t = page.getTotaux();
        if (t != null) {
            writer.writeNext(ligneTotauxExportDetailPdv(t, page));
        }
    }
    return out.toByteArray();
}

public byte[] genererExcelDetailPdv(String dateDebut, String dateFin,
                                    List<String> companyIds, List<String> shopIds,
                                    List<String> companyNames, List<String> shopNames,
                                    List<String> produits, List<String> productTypes,
                                    List<String> flags, List<String> datesTrs,
                                    String exercice) throws java.io.IOException {
    DetailPdvPageDTO page = getDetailPdv(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, 0, LIMITE_EXPORT_DETAIL_PDV);

    try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
        org.apache.poi.ss.usermodel.Sheet feuille = workbook.createSheet("Detail PDV");

        org.apache.poi.ss.usermodel.CellStyle styleEntete = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font policeEntete = workbook.createFont();
        policeEntete.setBold(true);
        policeEntete.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
        styleEntete.setFont(policeEntete);
        styleEntete.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new java.awt.Color(33, 30, 94), null));
        styleEntete.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

        org.apache.poi.ss.usermodel.CellStyle styleMontant = workbook.createCellStyle();
        styleMontant.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));

        int numeroLigne = 1;
        String[] entetes = entetesExportDetailPdv(page);
        org.apache.poi.ss.usermodel.Row ligneEntete = feuille.createRow(0);
        for (int i = 0; i < entetes.length; i++) {
            org.apache.poi.ss.usermodel.Cell c = ligneEntete.createCell(i);
            c.setCellValue(entetes[i]);
            c.setCellStyle(styleEntete);
        }

        for (DetailPdvDTO l : page.getLignes()) {
            ecrireLigneExcelDetailPdv(feuille.createRow(numeroLigne++), l, page, styleMontant);
        }

        DetailPdvTotauxDTO totaux = page.getTotaux();
        if (totaux != null) {
            ecrireLigneTotauxExcelDetailPdv(feuille.createRow(numeroLigne++), totaux, page, styleMontant);
        }

        for (int i = 0; i < entetes.length; i++) {
            feuille.autoSizeColumn(i);
        }

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        workbook.write(out);
        return out.toByteArray();
    }
}

public byte[] genererCsvDetailGlobal(String dateDebut, String dateFin,
                                     List<String> companyIds, List<String> shopIds,
                                     List<String> companyNames, List<String> shopNames,
                                     List<String> produits, List<String> productTypes,
                                     List<String> flags, List<String> datesTrs,
                                     String exercice) throws java.io.IOException {
    DetailGlobalPageDTO page = getDetailGlobal(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, 0, LIMITE_EXPORT_DETAIL_PDV);

    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    out.write(0xEF); out.write(0xBB); out.write(0xBF);

    try (com.opencsv.CSVWriter writer = new com.opencsv.CSVWriter(
            new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8),
            ';', com.opencsv.CSVWriter.NO_QUOTE_CHARACTER,
            com.opencsv.CSVWriter.DEFAULT_ESCAPE_CHARACTER, com.opencsv.CSVWriter.DEFAULT_LINE_END)) {

        writer.writeNext(new String[]{"sep=;"}, false);
        String[] entetes = entetesExportDetailGlobal(page);
        writer.writeNext(entetes);
        for (DetailGlobalLigneDTO l : page.getLignes()) {
            writer.writeNext(ligneExportDetailGlobal(l, page));
        }
        String[] totaux = ligneTotauxExportDetailGlobal(page);
        if (totaux != null) {
            writer.writeNext(totaux);
        }
    }
    return out.toByteArray();
}

public byte[] genererExcelDetailGlobal(String dateDebut, String dateFin,
                                       List<String> companyIds, List<String> shopIds,
                                       List<String> companyNames, List<String> shopNames,
                                       List<String> produits, List<String> productTypes,
                                       List<String> flags, List<String> datesTrs,
                                       String exercice) throws java.io.IOException {
    DetailGlobalPageDTO page = getDetailGlobal(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, 0, LIMITE_EXPORT_DETAIL_PDV);

    try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
        org.apache.poi.ss.usermodel.Sheet feuille = workbook.createSheet("Rapport Global");

        org.apache.poi.ss.usermodel.CellStyle styleEntete = creerStyleEnteteExcel(
                workbook, new java.awt.Color(33, 30, 94), org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
        org.apache.poi.ss.usermodel.CellStyle styleMontant = workbook.createCellStyle();
        styleMontant.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));

        int numeroLigne = ecrireEntetesExcelDetailGlobal(feuille, page, workbook, styleEntete);

        for (DetailGlobalLigneDTO l : page.getLignes()) {
            ecrireLigneExcelDetailGlobal(feuille.createRow(numeroLigne++), l, page, styleMontant);
        }

        if (page.getTotauxPdv() != null) {
            ecrireLigneTotauxExcelDetailGlobal(feuille.createRow(numeroLigne++), page, styleMontant);
        }

        int nombreColonnes = entetesExportDetailGlobal(page).length;
        for (int i = 0; i < nombreColonnes; i++) {
            feuille.autoSizeColumn(i);
        }

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        workbook.write(out);
        return out.toByteArray();
    }
}

private org.apache.poi.ss.usermodel.CellStyle creerStyleEnteteExcel(
        org.apache.poi.xssf.usermodel.XSSFWorkbook workbook, java.awt.Color fond, short couleurTexte) {
    org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
    org.apache.poi.ss.usermodel.Font police = workbook.createFont();
    police.setBold(true);
    police.setColor(couleurTexte);
    style.setFont(police);
    style.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(fond, null));
    style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
    style.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
    return style;
}

private int ecrireEntetesExcelDetailGlobal(org.apache.poi.ss.usermodel.Sheet feuille,
                                           DetailGlobalPageDTO page,
                                           org.apache.poi.xssf.usermodel.XSSFWorkbook workbook,
                                           org.apache.poi.ss.usermodel.CellStyle styleEnteteBase) {
    org.apache.poi.ss.usermodel.Row ligneMois = feuille.createRow(0);
    org.apache.poi.ss.usermodel.Row ligneColonnes = feuille.createRow(1);
    java.util.List<String> entetesBase = entetesBaseExportDetailGlobal(page);
    java.awt.Color[] fondsMois = {
            new java.awt.Color(242, 153, 102),
            new java.awt.Color(230, 126, 90)
    };
    java.awt.Color[] fondsSousMois = {
            new java.awt.Color(91, 155, 213),
            new java.awt.Color(112, 173, 71)
    };

    int col = 0;
    for (String entete : entetesBase) {
        org.apache.poi.ss.usermodel.Cell celluleBandeau = ligneMois.createCell(col);
        celluleBandeau.setCellStyle(styleEnteteBase);
        org.apache.poi.ss.usermodel.Cell celluleLibelle = ligneColonnes.createCell(col);
        celluleLibelle.setCellValue(entete);
        celluleLibelle.setCellStyle(styleEnteteBase);
        col++;
    }

    String[] sousColonnesMois = {"CA HT", "Commission shop", "Reste"};
    for (int indexMois = 0; indexMois < page.getMoisColonnes().size(); indexMois++) {
        String code = page.getMoisColonnes().get(indexMois);
        int debutCol = col;
        org.apache.poi.ss.usermodel.CellStyle styleMois = creerStyleEnteteExcel(
                workbook, fondsMois[indexMois % fondsMois.length],
                org.apache.poi.ss.usermodel.IndexedColors.BLACK.getIndex());
        org.apache.poi.ss.usermodel.CellStyle styleSousMois = creerStyleEnteteExcel(
                workbook, fondsSousMois[indexMois % fondsSousMois.length],
                org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());

        for (int offset = 0; offset < 3; offset++) {
            org.apache.poi.ss.usermodel.Cell bandeau = ligneMois.createCell(debutCol + offset);
            bandeau.setCellStyle(styleMois);
            if (offset == 0) {
                bandeau.setCellValue(libelleMoisExcel(code));
            }
        }
        feuille.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, debutCol, debutCol + 2));

        for (int offset = 0; offset < 3; offset++) {
            org.apache.poi.ss.usermodel.Cell sousCol = ligneColonnes.createCell(debutCol + offset);
            sousCol.setCellValue(sousColonnesMois[offset]);
            sousCol.setCellStyle(styleSousMois);
        }
        col += 3;
    }

    int debutTotal = col;
    for (int offset = 0; offset < 3; offset++) {
        org.apache.poi.ss.usermodel.Cell bandeau = ligneMois.createCell(debutTotal + offset);
        bandeau.setCellStyle(styleEnteteBase);
        if (offset == 0) {
            bandeau.setCellValue("Total période");
        }
    }
    feuille.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, debutTotal, debutTotal + 2));

    for (int offset = 0; offset < 3; offset++) {
        org.apache.poi.ss.usermodel.Cell sousCol = ligneColonnes.createCell(debutTotal + offset);
        sousCol.setCellValue(sousColonnesMois[offset]);
        sousCol.setCellStyle(styleEnteteBase);
    }

    return 2;
}

private java.util.List<String> entetesBaseExportDetailGlobal(DetailGlobalPageDTO page) {
    java.util.List<String> entetes = new java.util.ArrayList<>(java.util.List.of(
            "Company ID", "Company Name", "Shop ID", "Shop Name", "Shop Type",
            "Shop Statut", "Responsable régional"));
    if (page.isColonneTypeProduit()) {
        entetes.add("Type de produit");
    }
    if (page.isColonneProduit()) {
        entetes.add("Produit");
    }
    entetes.add("Nbr Trx");
    entetes.add("Flux");
    entetes.add("CA HT");
    entetes.add("CA TTC");
    return entetes;
}

private String libelleMoisExcel(String code) {
    String[] parts = code.split("-");
    int annee = Integer.parseInt(parts[0]);
    int mois = Integer.parseInt(parts[1]);
    java.time.LocalDate date = java.time.LocalDate.of(annee, mois, 1);
    return date.format(java.time.format.DateTimeFormatter.ofPattern("MMM-yy", java.util.Locale.ENGLISH));
}

private String[] entetesExportDetailGlobal(DetailGlobalPageDTO page) {
    java.util.List<String> entetes = entetesBaseExportDetailGlobal(page);
    for (String code : page.getMoisColonnes()) {
        String libelle = libelleMois(code);
        entetes.add(libelle + " CA HT");
        entetes.add(libelle + " Commission shop");
        entetes.add(libelle + " Reste");
    }
    entetes.add("Total période CA HT");
    entetes.add("Total période Commission shop");
    entetes.add("Total période Reste");
    return entetes.toArray(new String[0]);
}

private String[] ligneExportDetailGlobal(DetailGlobalLigneDTO l, DetailGlobalPageDTO page) {
    java.util.List<String> valeurs = new java.util.ArrayList<>(java.util.List.of(
            valeurExport(l.getCompanyId()), valeurExport(l.getCompanyName()),
            valeurExport(l.getShopId()), valeurExport(l.getShopName()),
            valeurExport(l.getShopType()), valeurExport(l.getShopStatut()),
            valeurExport(l.getRegional())));
    if (page.isColonneTypeProduit()) {
        valeurs.add(valeurExport(l.getProductType()));
    }
    if (page.isColonneProduit()) {
        valeurs.add(valeurExport(l.getProduit()));
    }
    valeurs.add(String.valueOf(l.getNbrTrx()));
    valeurs.add(l.getFlux().toPlainString());
    valeurs.add(l.getCaHt().toPlainString());
    valeurs.add(l.getCaTtc().toPlainString());
    for (DetailGlobalMoisDTO m : l.getMois()) {
        valeurs.add(m.getCaHt().toPlainString());
        valeurs.add(m.getCommissionShop().toPlainString());
        valeurs.add(m.getReste().toPlainString());
    }
    DetailGlobalMoisDTO total = l.getTotal();
    valeurs.add(total.getCaHt().toPlainString());
    valeurs.add(total.getCommissionShop().toPlainString());
    valeurs.add(total.getReste().toPlainString());
    return valeurs.toArray(new String[0]);
}

private String[] ligneTotauxExportDetailGlobal(DetailGlobalPageDTO page) {
    DetailPdvTotauxDTO t = page.getTotauxPdv();
    if (t == null) {
        return null;
    }
    java.util.List<String> valeurs = new java.util.ArrayList<>(java.util.List.of(
            "TOTAL", "", "", "", "", "", ""));
    if (page.isColonneTypeProduit()) {
        valeurs.add("");
    }
    if (page.isColonneProduit()) {
        valeurs.add("");
    }
    valeurs.add(String.valueOf(t.getNbrTrx()));
    valeurs.add(t.getFlux().toPlainString());
    valeurs.add(t.getCaHt().toPlainString());
    valeurs.add(t.getCaTtc().toPlainString());
    for (DetailGlobalMoisDTO m : page.getTotauxParMois()) {
        valeurs.add(m.getCaHt().toPlainString());
        valeurs.add(m.getCommissionShop().toPlainString());
        valeurs.add(m.getReste().toPlainString());
    }
    DetailGlobalMoisDTO totaux = page.getTotaux();
    if (totaux != null) {
        valeurs.add(totaux.getCaHt().toPlainString());
        valeurs.add(totaux.getCommissionShop().toPlainString());
        valeurs.add(totaux.getReste().toPlainString());
    } else {
        valeurs.add("");
        valeurs.add("");
        valeurs.add("");
    }
    return valeurs.toArray(new String[0]);
}

private void ecrireLigneExcelDetailGlobal(org.apache.poi.ss.usermodel.Row row, DetailGlobalLigneDTO l,
                                         DetailGlobalPageDTO page,
                                         org.apache.poi.ss.usermodel.CellStyle styleMontant) {
    int c = 0;
    row.createCell(c++).setCellValue(valeurExport(l.getCompanyId()));
    row.createCell(c++).setCellValue(valeurExport(l.getCompanyName()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopId()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopName()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopType()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopStatut()));
    row.createCell(c++).setCellValue(valeurExport(l.getRegional()));
    if (page.isColonneTypeProduit()) {
        row.createCell(c++).setCellValue(valeurExport(l.getProductType()));
    }
    if (page.isColonneProduit()) {
        row.createCell(c++).setCellValue(valeurExport(l.getProduit()));
    }
    row.createCell(c++).setCellValue(l.getNbrTrx());
    setMontantCell(row.createCell(c++), l.getFlux(), styleMontant);
    setMontantCell(row.createCell(c++), l.getCaHt(), styleMontant);
    setMontantCell(row.createCell(c++), l.getCaTtc(), styleMontant);
    for (DetailGlobalMoisDTO m : l.getMois()) {
        setMontantCell(row.createCell(c++), m.getCaHt(), styleMontant);
        setMontantCell(row.createCell(c++), m.getCommissionShop(), styleMontant);
        setMontantCell(row.createCell(c++), m.getReste(), styleMontant);
    }
    DetailGlobalMoisDTO total = l.getTotal();
    setMontantCell(row.createCell(c++), total.getCaHt(), styleMontant);
    setMontantCell(row.createCell(c++), total.getCommissionShop(), styleMontant);
    setMontantCell(row.createCell(c++), total.getReste(), styleMontant);
}

private void ecrireLigneTotauxExcelDetailGlobal(org.apache.poi.ss.usermodel.Row row,
                                               DetailGlobalPageDTO page,
                                               org.apache.poi.ss.usermodel.CellStyle styleMontant) {
    DetailPdvTotauxDTO t = page.getTotauxPdv();
    int c = 0;
    row.createCell(c++).setCellValue("TOTAL");
    for (int i = 0; i < 6; i++) {
        row.createCell(c++).setCellValue("");
    }
    if (page.isColonneTypeProduit()) {
        row.createCell(c++).setCellValue("");
    }
    if (page.isColonneProduit()) {
        row.createCell(c++).setCellValue("");
    }
    row.createCell(c++).setCellValue(t.getNbrTrx());
    setMontantCell(row.createCell(c++), t.getFlux(), styleMontant);
    setMontantCell(row.createCell(c++), t.getCaHt(), styleMontant);
    setMontantCell(row.createCell(c++), t.getCaTtc(), styleMontant);
    for (DetailGlobalMoisDTO m : page.getTotauxParMois()) {
        setMontantCell(row.createCell(c++), m.getCaHt(), styleMontant);
        setMontantCell(row.createCell(c++), m.getCommissionShop(), styleMontant);
        setMontantCell(row.createCell(c++), m.getReste(), styleMontant);
    }
    DetailGlobalMoisDTO totaux = page.getTotaux();
    if (totaux != null) {
        setMontantCell(row.createCell(c++), totaux.getCaHt(), styleMontant);
        setMontantCell(row.createCell(c++), totaux.getCommissionShop(), styleMontant);
        setMontantCell(row.createCell(c++), totaux.getReste(), styleMontant);
    }
}

private String[] entetesExportDetailPdv(DetailPdvPageDTO page) {
    java.util.List<String> entetes = new java.util.ArrayList<>(java.util.List.of(
            "Company ID", "Company Name", "Shop ID", "Shop Name", "Shop Type",
            "Shop Statut", "Responsable régional"));
    if (page.isColonneTypeProduit()) {
        entetes.add("Type de produit");
    }
    if (page.isColonneProduit()) {
        entetes.add("Produit");
    }
    entetes.add("Nbr Trx");
    entetes.add("Flux");
    entetes.add("CA HT");
    entetes.add("CA TTC");
    return entetes.toArray(new String[0]);
}

private String[] ligneExportDetailPdv(DetailPdvDTO l, DetailPdvPageDTO page) {
    java.util.List<String> valeurs = new java.util.ArrayList<>(java.util.List.of(
            valeurExport(l.getCompanyId()), valeurExport(l.getCompanyName()),
            valeurExport(l.getShopId()), valeurExport(l.getShopName()),
            valeurExport(l.getShopType()), valeurExport(l.getShopStatut()),
            valeurExport(l.getRegional())));
    if (page.isColonneTypeProduit()) {
        valeurs.add(valeurExport(l.getProductType()));
    }
    if (page.isColonneProduit()) {
        valeurs.add(valeurExport(l.getProduit()));
    }
    valeurs.add(String.valueOf(l.getNbrTrx()));
    valeurs.add(l.getFlux().toPlainString());
    valeurs.add(l.getCaHt().toPlainString());
    valeurs.add(l.getCaTtc().toPlainString());
    return valeurs.toArray(new String[0]);
}

private String[] ligneTotauxExportDetailPdv(DetailPdvTotauxDTO t, DetailPdvPageDTO page) {
    java.util.List<String> valeurs = new java.util.ArrayList<>(java.util.List.of(
            "TOTAL", "", "", "", "", "", ""));
    if (page.isColonneTypeProduit()) {
        valeurs.add("");
    }
    if (page.isColonneProduit()) {
        valeurs.add("");
    }
    valeurs.add(String.valueOf(t.getNbrTrx()));
    valeurs.add(t.getFlux().toPlainString());
    valeurs.add(t.getCaHt().toPlainString());
    valeurs.add(t.getCaTtc().toPlainString());
    return valeurs.toArray(new String[0]);
}

private String valeurExport(String valeur) {
    return valeur != null ? valeur : "";
}

private void ecrireLigneExcelDetailPdv(org.apache.poi.ss.usermodel.Row row, DetailPdvDTO l,
                                       DetailPdvPageDTO page,
                                       org.apache.poi.ss.usermodel.CellStyle styleMontant) {
    int c = 0;
    row.createCell(c++).setCellValue(valeurExport(l.getCompanyId()));
    row.createCell(c++).setCellValue(valeurExport(l.getCompanyName()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopId()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopName()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopType()));
    row.createCell(c++).setCellValue(valeurExport(l.getShopStatut()));
    row.createCell(c++).setCellValue(valeurExport(l.getRegional()));
    if (page.isColonneTypeProduit()) {
        row.createCell(c++).setCellValue(valeurExport(l.getProductType()));
    }
    if (page.isColonneProduit()) {
        row.createCell(c++).setCellValue(valeurExport(l.getProduit()));
    }
    row.createCell(c++).setCellValue(l.getNbrTrx());
    setMontantCell(row.createCell(c++), l.getFlux(), styleMontant);
    setMontantCell(row.createCell(c++), l.getCaHt(), styleMontant);
    setMontantCell(row.createCell(c++), l.getCaTtc(), styleMontant);
}

private void ecrireLigneTotauxExcelDetailPdv(org.apache.poi.ss.usermodel.Row row, DetailPdvTotauxDTO t,
                                            DetailPdvPageDTO page,
                                            org.apache.poi.ss.usermodel.CellStyle styleMontant) {
    int c = 0;
    row.createCell(c++).setCellValue("TOTAL");
    for (int i = 0; i < 6; i++) {
        row.createCell(c++).setCellValue("");
    }
    if (page.isColonneTypeProduit()) {
        row.createCell(c++).setCellValue("");
    }
    if (page.isColonneProduit()) {
        row.createCell(c++).setCellValue("");
    }
    row.createCell(c++).setCellValue(t.getNbrTrx());
    setMontantCell(row.createCell(c++), t.getFlux(), styleMontant);
    setMontantCell(row.createCell(c++), t.getCaHt(), styleMontant);
    setMontantCell(row.createCell(c++), t.getCaTtc(), styleMontant);
}

private LocalDate[] validerPeriodeObligatoire(String dateDebut, String dateFin, int anneeExercice) {
    LocalDate[] periode = validerPeriodeObligatoire(dateDebut, dateFin);
    validerPeriodeDansExercice(periode[0], periode[1], anneeExercice);
    return periode;
}

private LocalDate[] validerPeriodeObligatoire(String dateDebut, String dateFin) {
    if (dateDebut == null || dateDebut.isBlank() || dateFin == null || dateFin.isBlank()) {
        throw new IllegalArgumentException("La période (dateDebut et dateFin) est obligatoire.");
    }
    LocalDate debut = LocalDate.parse(dateDebut);
    LocalDate fin = LocalDate.parse(dateFin);
    if (debut.isAfter(fin)) {
        throw new IllegalArgumentException("dateDebut doit être antérieure ou égale à dateFin.");
    }
    return new LocalDate[]{debut, fin};
}

private void appendInFilter(StringBuilder sql, String colonne, String paramName, List<String> valeurs) {
    if (valeurs != null && !valeurs.isEmpty()) {
        sql.append(" AND ").append(colonne).append(" IN (:").append(paramName).append(") ");
    }
}

private void appendInIdFilter(StringBuilder sql, String colonne, String paramName, List<String> valeurs) {
    if (valeurs != null && !valeurs.isEmpty()) {
        sql.append(" AND CAST(").append(colonne).append(" AS CHAR) IN (:").append(paramName).append(") ");
    }
}

private void appendInStringFilter(StringBuilder sql, String colonne, String paramName, List<String> valeurs) {
    if (valeurs != null && !valeurs.isEmpty()) {
        sql.append(" AND ").append(colonne).append(" IN (:").append(paramName).append(") ");
    }
}

private static final String COL_SHOP_NOM = "COALESCE(d.nom, t.agence_nom)";

private void appendDetailFiltresCommuns(StringBuilder sql,
                                        List<String> companyIds, List<String> shopIds,
                                        List<String> companyNames, List<String> shopNames,
                                        List<String> produits, List<String> productTypes,
                                        List<String> flags, List<String> datesTrs) {
    appendInIdFilter(sql, "t.Company_ID", "companyIds", companyIds);
    appendInIdFilter(sql, "t.Shop_id", "shopIds", shopIds);
    appendInStringFilter(sql, "t.Company_Name", "companyNames", companyNames);
    appendInStringFilter(sql, COL_SHOP_NOM, "shopNames", shopNames);
    appendInFilter(sql, "t.produit", "produits", produits);
    appendInFilter(sql, "t.product_type", "productTypes", productTypes);
    appendCommissionFlagFilter(sql, flags);
    appendCommissionDateTrsFilter(sql, datesTrs);
    sql.append(" AND t.annee = :anneeExercice ");
}

private void appendCommissionFlagFilter(StringBuilder sql, List<String> flags) {
    if (flags == null || flags.isEmpty()) {
        return;
    }
    sql.append(" AND (EXISTS (SELECT 1 FROM commission_table_dp cdp_f ")
            .append("WHERE t.Reference_ID = cdp_f.Reference_ID ")
            .append("AND cdp_f.PRIVATE_DATA_1 IN (:flags)) OR EXISTS (SELECT 1 FROM commission_table c_f ")
            .append("WHERE t.Reference_ID = c_f.Reference_ID ")
            .append("AND c_f.PRIVATE_DATA_1 IN (:flags))) ");
}

private void appendCommissionDateTrsFilter(StringBuilder sql, List<String> datesTrs) {
    if (datesTrs == null || datesTrs.isEmpty()) {
        return;
    }
    sql.append(" AND (EXISTS (SELECT 1 FROM commission_table_dp cdp_d ")
            .append("WHERE t.Reference_ID = cdp_d.Reference_ID ")
            .append("AND cdp_d.PRIVATE_DATA_4 IN (:datesTrs)) OR EXISTS (SELECT 1 FROM commission_table c_d ")
            .append("WHERE t.Reference_ID = c_d.Reference_ID ")
            .append("AND c_d.PRIVATE_DATA_4 IN (:datesTrs))) ");
}

private void appliquerTimeoutQuery(Query query) {
    int timeoutMs = TIMEOUT_REQUETE_DETAIL_SEC * 1000;
    query.setHint("jakarta.persistence.query.timeout", timeoutMs);
    query.setHint("org.hibernate.timeout", TIMEOUT_REQUETE_DETAIL_SEC);
}

private void appliquerParametresDetail(Query query,
                                       List<String> companyIds, List<String> shopIds,
                                       List<String> companyNames, List<String> shopNames,
                                       List<String> produits, List<String> productTypes,
                                       List<String> flags, List<String> datesTrs,
                                       int anneeExercice) {
    query.setParameter("anneeExercice", anneeExercice);
    if (companyIds != null && !companyIds.isEmpty()) query.setParameter("companyIds", companyIds);
    if (shopIds != null && !shopIds.isEmpty()) query.setParameter("shopIds", shopIds);
    if (companyNames != null && !companyNames.isEmpty()) query.setParameter("companyNames", companyNames);
    if (shopNames != null && !shopNames.isEmpty()) query.setParameter("shopNames", shopNames);
    if (produits != null && !produits.isEmpty()) query.setParameter("produits", produits);
    if (productTypes != null && !productTypes.isEmpty()) query.setParameter("productTypes", productTypes);
    if (flags != null && !flags.isEmpty()) query.setParameter("flags", flags);
    if (datesTrs != null && !datesTrs.isEmpty()) query.setParameter("datesTrs", datesTrs);
}

@SuppressWarnings("unchecked")
private List<String> mapRowsToStrings(List<?> rows) {
    return rows.stream()
            .map(row -> row instanceof Object[] ? objectToString(((Object[]) row)[0]) : objectToString(row))
            .filter(s -> s != null && !s.isBlank())
            .collect(Collectors.toList());
}

@SuppressWarnings("unchecked")
private List<String> nativeQueryAsStrings(String sql) {
    List<Object> rows = entityManager.createNativeQuery(sql).getResultList();
    return rows.stream()
            .map(row -> row instanceof Object[] ? objectToString(((Object[]) row)[0]) : objectToString(row))
            .filter(s -> s != null && !s.isBlank())
            .collect(Collectors.toList());
}

@SuppressWarnings("unchecked")
private List<String> nativeQueryAsStringsLimite(String sql, int limite) {
    Query query = entityManager.createNativeQuery(sql);
    query.setMaxResults(limite);
    List<Object> rows = query.getResultList();
    return rows.stream()
            .map(row -> row instanceof Object[] ? objectToString(((Object[]) row)[0]) : objectToString(row))
            .filter(s -> s != null && !s.isBlank())
            .collect(Collectors.toList());
}

private List<String> mergeDistinct(List<String> base, List<String> extra) {
    java.util.TreeSet<String> set = new java.util.TreeSet<>();
    if (base != null) set.addAll(base);
    if (extra != null) set.addAll(extra);
    return new java.util.ArrayList<>(set);
}

private String objectToString(Object valeur) {
    return valeur == null ? null : String.valueOf(valeur);
}

}