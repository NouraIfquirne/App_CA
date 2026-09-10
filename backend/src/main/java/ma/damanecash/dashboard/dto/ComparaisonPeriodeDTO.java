package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;


public class ComparaisonPeriodeDTO {

    private BigDecimal caPeriodeActuelle;
    private BigDecimal caPeriodeComparaison;
    private BigDecimal ecartAbsolu;
    private Double tauxEvolutionPourcentage;

    public ComparaisonPeriodeDTO(BigDecimal caPeriodeActuelle, BigDecimal caPeriodeComparaison) {
        this.caPeriodeActuelle = caPeriodeActuelle;
        this.caPeriodeComparaison = caPeriodeComparaison;
        this.ecartAbsolu = caPeriodeActuelle.subtract(caPeriodeComparaison);
        if (caPeriodeComparaison.compareTo(BigDecimal.ZERO) != 0) {
            this.tauxEvolutionPourcentage = ecartAbsolu
                    .divide(caPeriodeComparaison, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        } else {
            this.tauxEvolutionPourcentage = null; // évite une division par zéro
        }
    }

    public BigDecimal getCaPeriodeActuelle() { return caPeriodeActuelle; }
    public BigDecimal getCaPeriodeComparaison() { return caPeriodeComparaison; }
    public BigDecimal getEcartAbsolu() { return ecartAbsolu; }
    public Double getTauxEvolutionPourcentage() { return tauxEvolutionPourcentage; }
}