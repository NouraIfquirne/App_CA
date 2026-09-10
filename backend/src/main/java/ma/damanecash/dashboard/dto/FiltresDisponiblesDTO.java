package ma.damanecash.dashboard.dto;

import java.util.List;

/**
 * Renvoie les valeurs distinctes réellement présentes en base pour
 * chaque filtre, plutôt que de coder en dur les options des menus
 * déroulants côté React (qui deviendraient vite obsolètes ou incomplètes).
 */
public class FiltresDisponiblesDTO {

    private List<Integer> annees;
    private List<String> regions;
    private List<String> typesAgence;
    private List<String> produits;
    private List<String> societes;
    private List<String> productTypes;
    private List<String> societeIds;

    public FiltresDisponiblesDTO(List<Integer> annees, List<String> regions,
                                   List<String> typesAgence, List<String> produits,
                                   List<String> societes, List<String> productTypes, List<String> societeIds) {
        this.annees = annees;
        this.regions = regions;
        this.typesAgence = typesAgence;
        this.produits = produits;
        this.societes = societes;
        this.productTypes = productTypes;
        this.societeIds = societeIds;
    }

    public List<Integer> getAnnees() { return annees; }
    public List<String> getRegions() { return regions; }
    public List<String> getTypesAgence() { return typesAgence; }
    public List<String> getProduits() { return produits; }
    public List<String> getSocietes() { return societes; }
    public List<String> getProductTypes() { return productTypes; }
    public List<String> getSocieteIds() { return societeIds; }
}