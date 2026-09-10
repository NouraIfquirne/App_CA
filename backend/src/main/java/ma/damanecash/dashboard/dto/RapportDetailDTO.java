package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RapportDetailDTO {
    private LocalDate dateJour;
    private String shopId;
    private String agenceNom;
    private String ville;
    private String region;
    private String typeAgence;
    private String companyName;
    private String produit;
    private String productType;
    private String referenceId;
    private BigDecimal caTtc;
    private BigDecimal caHt;
    private BigDecimal commissionTtc;
    private BigDecimal commissionHt;
    private BigDecimal resteTtc;
    private BigDecimal resteHt;

    public RapportDetailDTO(LocalDate dateJour, String shopId, String agenceNom, String ville,
                             String region, String typeAgence, String companyName,
                             String produit, String productType, String referenceId,
                             BigDecimal caTtc, BigDecimal caHt, BigDecimal commissionTtc,
                             BigDecimal commissionHt, BigDecimal resteTtc, BigDecimal resteHt) {
        this.dateJour = dateJour;
        this.shopId = shopId;
        this.agenceNom = agenceNom;
        this.ville = ville;
        this.region = region;
        this.typeAgence = typeAgence;
        this.companyName = companyName;
        this.produit = produit;
        this.productType = productType;
        this.referenceId = referenceId;
        this.caTtc = caTtc;
        this.caHt = caHt;
        this.commissionTtc = commissionTtc;
        this.commissionHt = commissionHt;
        this.resteTtc = resteTtc;
        this.resteHt = resteHt;
    }

    public LocalDate getDateJour() { return dateJour; }
    public String getShopId() { return shopId; }
    public String getAgenceNom() { return agenceNom; }
    public String getVille() { return ville; }
    public String getRegion() { return region; }
    public String getTypeAgence() { return typeAgence; }
    public String getCompanyName() { return companyName; }
    public String getProduit() { return produit; }
    public String getProductType() { return productType; }
    public String getReferenceId() { return referenceId; }
    public BigDecimal getCaTtc() { return caTtc; }
    public BigDecimal getCaHt() { return caHt; }
    public BigDecimal getCommissionTtc() { return commissionTtc; }
    public BigDecimal getCommissionHt() { return commissionHt; }
    public BigDecimal getResteTtc() { return resteTtc; }
    public BigDecimal getResteHt() { return resteHt; }
}