package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

/**
 * DTO générique réutilisé pour toute répartition "un libellé -> un CA" :
 * répartition par région, par agence, par produit, par société...
 * Évite de dupliquer une classe presque identique pour chaque axe.
 */
public class RepartitionDTO {

    private String libelle;
    private BigDecimal caTtc;
    private Long nbTransactions;
    private Double partPourcentage;   // calculé côté service, peut être null si non demandé

    public RepartitionDTO(String libelle, BigDecimal caTtc, Long nbTransactions) {
        this.libelle = libelle;
        this.caTtc = caTtc;
        this.nbTransactions = nbTransactions;
    }

    public String getLibelle() { return libelle; }
    public BigDecimal getCaTtc() { return caTtc; }
    public Long getNbTransactions() { return nbTransactions; }
    public Double getPartPourcentage() { return partPourcentage; }
    public void setPartPourcentage(Double partPourcentage) { this.partPourcentage = partPourcentage; }
}