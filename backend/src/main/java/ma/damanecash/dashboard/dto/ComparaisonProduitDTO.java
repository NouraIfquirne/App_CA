package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class ComparaisonProduitDTO {
    private String produit;

    private Long nbTransactionsN1;
    private BigDecimal volumeN1;
    private BigDecimal caHtN1;
    private Long nbPointsVenteN1;

    private Long nbTransactionsN;
    private BigDecimal volumeN;
    private BigDecimal caHtN;
    private Long nbPointsVenteN;

    private Double evolutionTransactionsPct;
    private Double evolutionVolumePct;
    private Double evolutionCaHtPct;

    public ComparaisonProduitDTO(String produit,
                                  Long nbTransactionsN1, BigDecimal volumeN1, BigDecimal caHtN1, Long nbPointsVenteN1,
                                  Long nbTransactionsN, BigDecimal volumeN, BigDecimal caHtN, Long nbPointsVenteN) {
        this.produit = produit;
        this.nbTransactionsN1 = nbTransactionsN1;
        this.volumeN1 = volumeN1;
        this.caHtN1 = caHtN1;
        this.nbPointsVenteN1 = nbPointsVenteN1;
        this.nbTransactionsN = nbTransactionsN;
        this.volumeN = volumeN;
        this.caHtN = caHtN;
        this.nbPointsVenteN = nbPointsVenteN;

        this.evolutionTransactionsPct = calculerEvolution(nbTransactionsN1, nbTransactionsN);
        this.evolutionVolumePct = calculerEvolution(volumeN1, volumeN);
        this.evolutionCaHtPct = calculerEvolution(caHtN1, caHtN);
    }

    private Double calculerEvolution(Long v1, Long v2) {
        if (v1 == null || v1 == 0) return null; // évite une division par zéro / évolution non calculable
        return ((v2 - v1) * 100.0) / v1;
    }

    private Double calculerEvolution(BigDecimal v1, BigDecimal v2) {
        if (v1 == null || v1.compareTo(BigDecimal.ZERO) == 0) return null;
        return v2.subtract(v1).divide(v1, 6, java.math.RoundingMode.HALF_UP)
                  .multiply(BigDecimal.valueOf(100)).doubleValue();
    }

    public String getProduit() { return produit; }
    public Long getNbTransactionsN1() { return nbTransactionsN1; }
    public BigDecimal getVolumeN1() { return volumeN1; }
    public BigDecimal getCaHtN1() { return caHtN1; }
    public Long getNbPointsVenteN1() { return nbPointsVenteN1; }
    public Long getNbTransactionsN() { return nbTransactionsN; }
    public BigDecimal getVolumeN() { return volumeN; }
    public BigDecimal getCaHtN() { return caHtN; }
    public Long getNbPointsVenteN() { return nbPointsVenteN; }
    public Double getEvolutionTransactionsPct() { return evolutionTransactionsPct; }
    public Double getEvolutionVolumePct() { return evolutionVolumePct; }
    public Double getEvolutionCaHtPct() { return evolutionCaHtPct; }
}