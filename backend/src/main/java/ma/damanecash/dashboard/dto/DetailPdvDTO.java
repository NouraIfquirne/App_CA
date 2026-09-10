package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class DetailPdvDTO {
    private String companyId;
    private String shopName;
    private String companyName;
    private String shopId;
    private String shopType;
    private String shopStatut;
    private String regional;
    private String produit;
    private String productType;
    private long nbrTrx;
    private BigDecimal flux;
    private BigDecimal caHt;
    private BigDecimal caTtc;

    public DetailPdvDTO(String companyId, String shopName, String companyName, String shopId,
                        String shopType, String shopStatut, String regional, String produit,
                        String productType, long nbrTrx, BigDecimal flux, BigDecimal caHt, BigDecimal caTtc) {
        this.companyId = companyId;
        this.shopName = shopName;
        this.companyName = companyName;
        this.shopId = shopId;
        this.shopType = shopType;
        this.shopStatut = shopStatut;
        this.regional = regional;
        this.produit = produit;
        this.productType = productType;
        this.nbrTrx = nbrTrx;
        this.flux = flux;
        this.caHt = caHt;
        this.caTtc = caTtc;
    }

    public String getCompanyId() { return companyId; }
    public String getShopName() { return shopName; }
    public String getCompanyName() { return companyName; }
    public String getShopId() { return shopId; }
    public String getShopType() { return shopType; }
    public String getShopStatut() { return shopStatut; }
    public String getRegional() { return regional; }
    public String getProduit() { return produit; }
    public String getProductType() { return productType; }
    public long getNbrTrx() { return nbrTrx; }
    public BigDecimal getFlux() { return flux; }
    public BigDecimal getCaHt() { return caHt; }
    public BigDecimal getCaTtc() { return caTtc; }
}
