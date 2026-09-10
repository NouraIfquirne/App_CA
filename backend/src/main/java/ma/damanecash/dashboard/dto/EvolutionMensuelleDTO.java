package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class EvolutionMensuelleDTO {
    private Integer mois;
    private BigDecimal caTtc;
    private Long nbTransactions;
    private Double tauxEvolution; // null pour le premier mois de la liste (pas de mois précédent)

    public EvolutionMensuelleDTO(Integer mois, BigDecimal caTtc, Long nbTransactions) {
        this.mois = mois;
        this.caTtc = caTtc;
        this.nbTransactions = nbTransactions;
    }

    public Integer getMois() { return mois; }
    public BigDecimal getCaTtc() { return caTtc; }
    public Long getNbTransactions() { return nbTransactions; }
    public Double getTauxEvolution() { return tauxEvolution; }
    public void setTauxEvolution(Double tauxEvolution) { this.tauxEvolution = tauxEvolution; }
}