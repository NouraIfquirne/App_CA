package ma.damanecash.dashboard.controller;

import ma.damanecash.dashboard.dto.*;
import ma.damanecash.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * GET /api/dashboard/kpi?annee=2026&mois=1&region=...
     * Cartes KPI du tableau de bord.
     */
    @GetMapping("/kpi")
public KpiGlobalDTO getKpiGlobaux(
        @RequestParam(required = false) Integer annee,
        @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence,
        @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId

    ) {

    return dashboardService.getKpiGlobaux(annee, mois, region, typeAgence, produit, productType, societe, societeId);
}

@GetMapping("/repartition/{axe}")
public List<RepartitionDTO> getRepartition(
        @PathVariable String axe,
        @RequestParam(required = false) Integer annee,
        @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence,
        @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId,
        @RequestParam(defaultValue = "10") int limit,
        @RequestParam(required = false) Boolean cumule) {

    String colonne = mapperAxeVersColonne(axe);
    return dashboardService.getRepartitionPar(colonne, annee, mois, region, typeAgence, produit, productType, societe, societeId, cumule, limit);
}

    /**
     * GET /api/dashboard/evolution?annee=2026&mois=1&region=...
     * Données pour la courbe d'évolution journalière.
     */
    @GetMapping("/evolution")
    public List<EvolutionDTO> getEvolution(
            @RequestParam Integer annee,
            @RequestParam Integer mois,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String typeAgence,
            @RequestParam(required = false) String agence,
            @RequestParam(required = false) String produit,
            @RequestParam(required = false) String productType,
            @RequestParam(required = false) String societe,
            @RequestParam(required = false) String societeId,
            @RequestParam(required = false) String familleProduit) {

        return dashboardService.getEvolutionJournaliere(annee, mois, region, ville, typeAgence, agence,
                produit, productType, societe, societeId, familleProduit);
    }

    /**
     * GET /api/dashboard/comparaison?annee1=2026&mois1=1&annee2=2025&mois2=12
     * Comparaison entre deux périodes libres.
     */
    @GetMapping("/comparaison")
    public ComparaisonPeriodeDTO comparerPeriodes(
            @RequestParam Integer annee1,
            @RequestParam Integer mois1,
            @RequestParam Integer annee2,
            @RequestParam Integer mois2) {

        return dashboardService.comparerPeriodes(annee1, mois1, annee2, mois2);
    }

    /**
     * GET /api/dashboard/filtres
     * Valeurs disponibles pour peupler les menus déroulants du frontend.
     */
    @GetMapping("/filtres")
public FiltresDisponiblesDTO getFiltresDisponibles(@RequestParam(required = false) String productType) {
    return dashboardService.getFiltresDisponibles(productType);
}

@GetMapping("/filtres-detail")
public FiltresDetailDisponiblesDTO getFiltresDetailDisponibles(
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam String exercice) {
    return dashboardService.getFiltresDetailDisponibles(productTypes, exercice);
}

@GetMapping("/detail-pdv")
public DetailPdvPageDTO getDetailPdv(
        @RequestParam String dateDebut,
        @RequestParam String dateFin,
        @RequestParam String exercice,
        @RequestParam(required = false) List<String> companyIds,
        @RequestParam(required = false) List<String> shopIds,
        @RequestParam(required = false) List<String> companyNames,
        @RequestParam(required = false) List<String> shopNames,
        @RequestParam(required = false) List<String> produits,
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam(required = false) List<String> flags,
        @RequestParam(required = false) List<String> datesTrs,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int taillePage) {

    return dashboardService.getDetailPdv(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, page, taillePage);
}

@GetMapping("/detail-pdv/rapport-global")
public DetailGlobalPageDTO getDetailGlobal(
        @RequestParam String dateDebut,
        @RequestParam String dateFin,
        @RequestParam String exercice,
        @RequestParam(required = false) List<String> companyIds,
        @RequestParam(required = false) List<String> shopIds,
        @RequestParam(required = false) List<String> companyNames,
        @RequestParam(required = false) List<String> shopNames,
        @RequestParam(required = false) List<String> produits,
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam(required = false) List<String> flags,
        @RequestParam(required = false) List<String> datesTrs,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int taillePage) {

    return dashboardService.getDetailGlobal(dateDebut, dateFin, companyIds, shopIds, companyNames,
            shopNames, produits, productTypes, flags, datesTrs, exercice, page, taillePage);
}

@GetMapping("/detail-pdv/rapport-global/export-csv")
public org.springframework.http.ResponseEntity<byte[]> exporterDetailGlobalCsv(
        @RequestParam String dateDebut,
        @RequestParam String dateFin,
        @RequestParam String exercice,
        @RequestParam(required = false) List<String> companyIds,
        @RequestParam(required = false) List<String> shopIds,
        @RequestParam(required = false) List<String> companyNames,
        @RequestParam(required = false) List<String> shopNames,
        @RequestParam(required = false) List<String> produits,
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam(required = false) List<String> flags,
        @RequestParam(required = false) List<String> datesTrs) throws java.io.IOException {

    byte[] contenu = dashboardService.genererCsvDetailGlobal(dateDebut, dateFin, companyIds, shopIds,
            companyNames, shopNames, produits, productTypes, flags, datesTrs, exercice);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=rapport_global.csv")
            .contentType(org.springframework.http.MediaType.parseMediaType("text/csv"))
            .body(contenu);
}

@GetMapping("/detail-pdv/rapport-global/export-excel")
public org.springframework.http.ResponseEntity<byte[]> exporterDetailGlobalExcel(
        @RequestParam String dateDebut,
        @RequestParam String dateFin,
        @RequestParam String exercice,
        @RequestParam(required = false) List<String> companyIds,
        @RequestParam(required = false) List<String> shopIds,
        @RequestParam(required = false) List<String> companyNames,
        @RequestParam(required = false) List<String> shopNames,
        @RequestParam(required = false) List<String> produits,
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam(required = false) List<String> flags,
        @RequestParam(required = false) List<String> datesTrs) throws java.io.IOException {

    byte[] contenu = dashboardService.genererExcelDetailGlobal(dateDebut, dateFin, companyIds, shopIds,
            companyNames, shopNames, produits, productTypes, flags, datesTrs, exercice);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=rapport_global.xlsx")
            .contentType(org.springframework.http.MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(contenu);
}

@GetMapping("/detail-pdv/export-csv")
public org.springframework.http.ResponseEntity<byte[]> exporterDetailPdvCsv(
        @RequestParam String dateDebut,
        @RequestParam String dateFin,
        @RequestParam String exercice,
        @RequestParam(required = false) List<String> companyIds,
        @RequestParam(required = false) List<String> shopIds,
        @RequestParam(required = false) List<String> companyNames,
        @RequestParam(required = false) List<String> shopNames,
        @RequestParam(required = false) List<String> produits,
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam(required = false) List<String> flags,
        @RequestParam(required = false) List<String> datesTrs) throws java.io.IOException {

    byte[] contenu = dashboardService.genererCsvDetailPdv(dateDebut, dateFin, companyIds, shopIds,
            companyNames, shopNames, produits, productTypes, flags, datesTrs, exercice);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=detail_pdv.csv")
            .contentType(org.springframework.http.MediaType.parseMediaType("text/csv"))
            .body(contenu);
}

@GetMapping("/detail-pdv/export-excel")
public org.springframework.http.ResponseEntity<byte[]> exporterDetailPdvExcel(
        @RequestParam String dateDebut,
        @RequestParam String dateFin,
        @RequestParam String exercice,
        @RequestParam(required = false) List<String> companyIds,
        @RequestParam(required = false) List<String> shopIds,
        @RequestParam(required = false) List<String> companyNames,
        @RequestParam(required = false) List<String> shopNames,
        @RequestParam(required = false) List<String> produits,
        @RequestParam(required = false) List<String> productTypes,
        @RequestParam(required = false) List<String> flags,
        @RequestParam(required = false) List<String> datesTrs) throws java.io.IOException {

    byte[] contenu = dashboardService.genererExcelDetailPdv(dateDebut, dateFin, companyIds, shopIds,
            companyNames, shopNames, produits, productTypes, flags, datesTrs, exercice);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=detail_pdv.xlsx")
            .contentType(org.springframework.http.MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(contenu);
}

   private String mapperAxeVersColonne(String axe) {
    return switch (axe) {
        case "region" -> "region";
        case "agences" -> "agence_nom";
        case "produits" -> "produit";
        case "types-agence" -> "type_agence";
        case "societes" -> "Company_Name";
        case "villes" -> "ville";
        case "familles" -> "famille_produit";
        default -> throw new IllegalArgumentException("Axe de répartition inconnu : " + axe);
    };
}
    

    @GetMapping("/evolution-mensuelle")
public List<EvolutionMensuelleDTO> getEvolutionMensuelle(@RequestParam Integer annee) {
    return dashboardService.getEvolutionMensuelle(annee);
}
@GetMapping("/rapport")
public List<RapportLigneDTO> getRapport(
        @RequestParam String groupBy,
        @RequestParam(required = false) Integer annee,
        @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) Integer jour,
        @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence,
        @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId,
        @RequestParam(required = false) String agence,
        @RequestParam(required = false) Boolean cumule,
        @RequestParam(required = false) String dateDebut,
        @RequestParam(required = false) String dateFin) {

    return dashboardService.getRapportAgrege(groupBy, annee, mois, jour, region, typeAgence,
            produit, productType, societe, societeId, agence, cumule, dateDebut, dateFin);
}

@GetMapping("/rapport/export-excel")
public org.springframework.http.ResponseEntity<byte[]> exporterExcelAgrege(
        @RequestParam String groupBy,
        @RequestParam(required = false) Integer annee,
        @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) Integer jour,
        @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence,
        @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId,
        @RequestParam(required = false) String agence,
        @RequestParam(required = false) Boolean cumule,
        @RequestParam(required = false) String dateDebut,
        @RequestParam(required = false) String dateFin) throws java.io.IOException {

    byte[] contenu = dashboardService.genererExcelAgrege(groupBy, annee, mois, jour, region, typeAgence,
            produit, productType, societe, societeId, agence, cumule, dateDebut, dateFin);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=rapport_" + groupBy + ".xlsx")
            .contentType(org.springframework.http.MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(contenu);
}

@GetMapping("/rapport-detail")
public RapportDetailPageDTO getRapportDetaille(
        @RequestParam(required = false) Integer annee,
        @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) Integer jour,
        @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence,
        @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId,
        @RequestParam(required = false) String dateDebut,
        @RequestParam(required = false) String dateFin,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int taillePage) {

    return dashboardService.getRapportDetaille(annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, dateDebut, dateFin, page, taillePage);
}
@GetMapping("/rapport/export-csv")
public org.springframework.http.ResponseEntity<byte[]> exporterCsv(
        @RequestParam String groupBy,
        @RequestParam(required = false) Integer annee,
        @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) Integer jour,
        @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence,
        @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId,
        @RequestParam(required = false) String agence,
        @RequestParam(required = false) Boolean cumule,
        @RequestParam(required = false) String dateDebut,
        @RequestParam(required = false) String dateFin) throws java.io.IOException {

    byte[] contenu = dashboardService.genererCsvAgrege(groupBy, annee, mois, jour, region, typeAgence,
            produit, productType, societe, societeId, agence, cumule, dateDebut, dateFin);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=rapport_" + groupBy + ".csv")
            .contentType(org.springframework.http.MediaType.parseMediaType("text/csv"))
            .body(contenu);
}

@GetMapping("/rapport-detail/export-csv")
public org.springframework.http.ResponseEntity<byte[]> exporterDetailCsv(
        @RequestParam(required = false) Integer annee, @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) Integer jour, @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence, @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType, @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId,@RequestParam(required = false) String dateDebut, 
        @RequestParam(required = false) String dateFin) throws java.io.IOException {

    byte[] contenu = dashboardService.genererCsvDetail(annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, dateDebut, dateFin);
    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=rapport_detail.csv")
            .contentType(org.springframework.http.MediaType.parseMediaType("text/csv"))
            .body(contenu);
}

@GetMapping("/rapport-detail/export-excel")
public org.springframework.http.ResponseEntity<byte[]> exporterDetailExcel(
        @RequestParam(required = false) Integer annee, @RequestParam(required = false) Integer mois,
        @RequestParam(required = false) Integer jour, @RequestParam(required = false) String region,
        @RequestParam(required = false) String typeAgence, @RequestParam(required = false) String produit,
        @RequestParam(required = false) String productType, @RequestParam(required = false) String societe,
        @RequestParam(required = false) String societeId, @RequestParam(required = false) String dateDebut, @RequestParam(required = false) String dateFin) throws java.io.IOException {

    byte[] contenu = dashboardService.genererExcelDetail(annee, mois, jour, region, typeAgence, produit, productType, societe, societeId, dateDebut, dateFin);
    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=rapport_detail.xlsx")
            .contentType(org.springframework.http.MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(contenu);
}

@GetMapping("/comparaison-produits")
public List<ComparaisonProduitDTO> getComparaisonProduits(
        @RequestParam int anneeA,
        @RequestParam int moisA,
        @RequestParam int anneeB,
        @RequestParam int moisB,
        @RequestParam(defaultValue = "true") boolean cumule,
        @RequestParam(required = false) String region,
        @RequestParam(defaultValue = "product_type") String groupBy,
        @RequestParam(required = false) List<String> produits) {

    return dashboardService.getComparaisonProduits(anneeA, moisA, anneeB, moisB, cumule, region, groupBy, produits);
}

@GetMapping("/comparaison-produits/export-excel")
public org.springframework.http.ResponseEntity<byte[]> exporterComparaisonExcel(
        @RequestParam int anneeA,
        @RequestParam int moisA,
        @RequestParam int anneeB,
        @RequestParam int moisB,
        @RequestParam(defaultValue = "true") boolean cumule,
        @RequestParam(required = false) String region,
        @RequestParam(defaultValue = "product_type") String groupBy,
        @RequestParam(required = false) List<String> produits) throws java.io.IOException {

    byte[] contenu = dashboardService.genererExcelComparaison(
            anneeA, moisA, anneeB, moisB, cumule, region, groupBy, produits);

    return org.springframework.http.ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=comparaison.xlsx")
            .contentType(org.springframework.http.MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(contenu);
}
}