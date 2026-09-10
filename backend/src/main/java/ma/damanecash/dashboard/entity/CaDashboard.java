package ma.damanecash.dashboard.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mapping en lecture seule de la vue vw_ca_dashboard (base dc_data).
 * @Immutable + @Subselect : indique à Hibernate que cette "entité" n'est
 * pas une vraie table — aucune tentative d'INSERT/UPDATE/DELETE ne doit
 * être générée, et aucune clé primaire technique n'existe réellement.
 */
@Entity
@Immutable
@Subselect("SELECT * FROM vw_ca_dashboard")
public class CaDashboard {

    // Pas de vraie clé primaire dans la vue : on utilise Reference_ID,
    // qui est unique par transaction, comme identifiant technique JPA.
    @Id
    @Column(name = "Reference_ID")
    private String referenceId;

    @Column(name = "Date_trs")
    private LocalDate dateTransaction;

    @Column(name = "annee")
    private Integer annee;

    @Column(name = "mois")
    private Integer mois;

    @Column(name = "jour")
    private Integer jour;

    @Column(name = "Shop_id")
    private String shopId;

    @Column(name = "agence_nom")
    private String agenceNom;

    @Column(name = "type_agence")
    private String typeAgence;

    @Column(name = "ville")
    private String ville;

    @Column(name = "region")
    private String region;

    @Column(name = "type_source")
    private String typeSource;

    @Column(name = "Company_ID")
    private String companyId;

    @Column(name = "Company_Name")
    private String companyName;

    @Column(name = "produit_source")
    private String produitSource;

    @Column(name = "produit")
    private String produit;

    @Column(name = "famille_produit")
    private String familleProduit;

    @Column(name = "Product_Type")
    private String productType;

    @Column(name = "source_base")
    private String sourceBase;

    @Column(name = "ca_ttc")
    private BigDecimal caTtc;

    @Column(name = "ca_ht")
    private BigDecimal caHt;

    @Column(name = "commission_ttc")
    private BigDecimal commissionTtc;

    @Column(name = "commission_ht")
    private BigDecimal commissionHt;

    @Column(name = "reste_ttc")
    private BigDecimal resteTtc;

    @Column(name = "reste_ht")
    private BigDecimal resteHt;

    @Column(name = "Amount_Mad")
    private BigDecimal amountMad;

    // --- Getters uniquement (pas de setters : entité en lecture seule) ---

    public String getReferenceId() { return referenceId; }
    public LocalDate getDateTransaction() { return dateTransaction; }
    public Integer getAnnee() { return annee; }
    public Integer getMois() { return mois; }
    public Integer getJour() { return jour; }
    public String getShopId() { return shopId; }
    public String getAgenceNom() { return agenceNom; }
    public String getTypeAgence() { return typeAgence; }
    public String getVille() { return ville; }
    public String getRegion() { return region; }
    public String getTypeSource() { return typeSource; }
    public String getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getProduitSource() { return produitSource; }
    public String getProduit() { return produit; }
    public String getFamilleProduit() { return familleProduit; }
    public String getProductType() { return productType; }
    public String getSourceBase() { return sourceBase; }
    public BigDecimal getCaTtc() { return caTtc; }
    public BigDecimal getCaHt() { return caHt; }
    public BigDecimal getCommissionTtc() { return commissionTtc; }
    public BigDecimal getCommissionHt() { return commissionHt; }
    public BigDecimal getResteTtc() { return resteTtc; }
    public BigDecimal getResteHt() { return resteHt; }
    public BigDecimal getAmountMad() { return amountMad; }
}