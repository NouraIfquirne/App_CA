package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class DetailGlobalMoisDTO {
    private String code;
    private String libelle;
    private BigDecimal caHt;
    private BigDecimal commissionShop;
    private BigDecimal reste;

    public DetailGlobalMoisDTO(String code, String libelle, BigDecimal caHt,
                               BigDecimal commissionShop, BigDecimal reste) {
        this.code = code;
        this.libelle = libelle;
        this.caHt = caHt;
        this.commissionShop = commissionShop;
        this.reste = reste;
    }

    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
    public BigDecimal getCaHt() { return caHt; }
    public BigDecimal getCommissionShop() { return commissionShop; }
    public BigDecimal getReste() { return reste; }
}
