package ma.damanecash.dashboard.dto;

import java.util.List;

public class FiltresDetailDisponiblesDTO {
    private List<String> companyIds;
    private List<String> shopIds;
    private List<String> companyNames;
    private List<String> shopNames;
    private List<String> produits;
    private List<String> productTypes;
    private List<String> flags;
    private List<String> datesTrs;

    public FiltresDetailDisponiblesDTO(List<String> companyIds, List<String> shopIds,
                                       List<String> companyNames, List<String> shopNames,
                                       List<String> produits, List<String> productTypes,
                                       List<String> flags, List<String> datesTrs) {
        this.companyIds = companyIds;
        this.shopIds = shopIds;
        this.companyNames = companyNames;
        this.shopNames = shopNames;
        this.produits = produits;
        this.productTypes = productTypes;
        this.flags = flags;
        this.datesTrs = datesTrs;
    }

    public List<String> getCompanyIds() { return companyIds; }
    public List<String> getShopIds() { return shopIds; }
    public List<String> getCompanyNames() { return companyNames; }
    public List<String> getShopNames() { return shopNames; }
    public List<String> getProduits() { return produits; }
    public List<String> getProductTypes() { return productTypes; }
    public List<String> getFlags() { return flags; }
    public List<String> getDatesTrs() { return datesTrs; }
}
