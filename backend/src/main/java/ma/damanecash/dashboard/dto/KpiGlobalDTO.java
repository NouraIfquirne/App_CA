package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class KpiGlobalDTO {

    private BigDecimal caTotalTtc;
    private BigDecimal caTotalHt;
    private BigDecimal commissionTotaleTtc;
    private BigDecimal commissionTotaleHt;
    private BigDecimal resteTotalTtc;
    private BigDecimal resteTotalHt;
    private Long nbTransactions;
    private Long nbPointsDeVenteActifs;

    // Constructeur pratique pour le mapping direct depuis une requête JPQL
    public KpiGlobalDTO(BigDecimal caTotalTtc, BigDecimal caTotalHt,
                         BigDecimal commissionTotaleTtc, BigDecimal commissionTotaleHt,
                         BigDecimal resteTotalTtc, BigDecimal resteTotalHt,
                         Long nbTransactions, Long nbPointsDeVenteActifs) {
        this.caTotalTtc = caTotalTtc;
        this.caTotalHt = caTotalHt;
        this.commissionTotaleTtc = commissionTotaleTtc;
        this.commissionTotaleHt = commissionTotaleHt;
        this.resteTotalTtc = resteTotalTtc;
        this.resteTotalHt = resteTotalHt;
        this.nbTransactions = nbTransactions;
        this.nbPointsDeVenteActifs = nbPointsDeVenteActifs;
    }

    // --- Getters uniquement (DTO immuable côté sortie) ---
    public BigDecimal getCaTotalTtc() { return caTotalTtc; }
    public BigDecimal getCaTotalHt() { return caTotalHt; }
    public BigDecimal getCommissionTotaleTtc() { return commissionTotaleTtc; }
    public BigDecimal getCommissionTotaleHt() { return commissionTotaleHt; }
    public BigDecimal getResteTotalTtc() { return resteTotalTtc; }
    public BigDecimal getResteTotalHt() { return resteTotalHt; }
    public Long getNbTransactions() { return nbTransactions; }
    public Long getNbPointsDeVenteActifs() { return nbPointsDeVenteActifs; }
}