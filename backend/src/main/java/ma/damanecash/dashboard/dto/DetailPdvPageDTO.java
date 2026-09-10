package ma.damanecash.dashboard.dto;

import java.util.List;

public class DetailPdvPageDTO {
    private List<DetailPdvDTO> lignes;
    private long totalLignes;
    private int page;
    private int taillePage;
    private boolean colonneTypeProduit;
    private boolean colonneProduit;
    private DetailPdvTotauxDTO totaux;

    public DetailPdvPageDTO(List<DetailPdvDTO> lignes, long totalLignes, int page, int taillePage,
                            boolean colonneTypeProduit, boolean colonneProduit,
                            DetailPdvTotauxDTO totaux) {
        this.lignes = lignes;
        this.totalLignes = totalLignes;
        this.page = page;
        this.taillePage = taillePage;
        this.colonneTypeProduit = colonneTypeProduit;
        this.colonneProduit = colonneProduit;
        this.totaux = totaux;
    }

    public List<DetailPdvDTO> getLignes() { return lignes; }
    public long getTotalLignes() { return totalLignes; }
    public int getPage() { return page; }
    public int getTaillePage() { return taillePage; }
    public boolean isColonneTypeProduit() { return colonneTypeProduit; }
    public boolean isColonneProduit() { return colonneProduit; }
    public DetailPdvTotauxDTO getTotaux() { return totaux; }
}
