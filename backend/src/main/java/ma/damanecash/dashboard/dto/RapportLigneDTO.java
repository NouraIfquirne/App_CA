package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;


public class RapportLigneDTO {
    private String libelle;
    private Long nbTransactions;
    private BigDecimal caTtc;
    private BigDecimal caHt;
    private BigDecimal commissionTtc;
    private BigDecimal commissionHt;
    private BigDecimal resteTtc;
    private BigDecimal resteHt;

    public RapportLigneDTO(String libelle, Long nbTransactions, BigDecimal caTtc, BigDecimal caHt,
                            BigDecimal commissionTtc, BigDecimal commissionHt,
                            BigDecimal resteTtc, BigDecimal resteHt) {
        this.libelle = libelle;
        this.nbTransactions = nbTransactions;
        this.caTtc = caTtc;
        this.caHt = caHt;
        this.commissionTtc = commissionTtc;
        this.commissionHt = commissionHt;
        this.resteTtc = resteTtc;
        this.resteHt = resteHt;
    }

    public String getLibelle() { return libelle; }
    public Long getNbTransactions() { return nbTransactions; }
    public BigDecimal getCaTtc() { return caTtc; }
    public BigDecimal getCaHt() { return caHt; }
    public BigDecimal getCommissionTtc() { return commissionTtc; }
    public BigDecimal getCommissionHt() { return commissionHt; }
    public BigDecimal getResteTtc() { return resteTtc; }
    public BigDecimal getResteHt() { return resteHt; }
}