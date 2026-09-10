package ma.damanecash.dashboard.dto;

import java.util.List;

public class DetailGlobalPageDTO {
    private List<DetailGlobalLigneDTO> lignes;
    private List<String> moisColonnes;
    private long totalLignes;
    private int page;
    private int taillePage;
    private boolean colonneTypeProduit;
    private boolean colonneProduit;
    private DetailGlobalMoisDTO totaux;
    private DetailPdvTotauxDTO totauxPdv;
    private List<DetailGlobalMoisDTO> totauxParMois;

    public DetailGlobalPageDTO(List<DetailGlobalLigneDTO> lignes, List<String> moisColonnes,
                               long totalLignes, int page, int taillePage,
                               boolean colonneTypeProduit, boolean colonneProduit,
                               DetailGlobalMoisDTO totaux, DetailPdvTotauxDTO totauxPdv,
                               List<DetailGlobalMoisDTO> totauxParMois) {
        this.lignes = lignes;
        this.moisColonnes = moisColonnes;
        this.totalLignes = totalLignes;
        this.page = page;
        this.taillePage = taillePage;
        this.colonneTypeProduit = colonneTypeProduit;
        this.colonneProduit = colonneProduit;
        this.totaux = totaux;
        this.totauxPdv = totauxPdv;
        this.totauxParMois = totauxParMois;
    }

    public List<DetailGlobalLigneDTO> getLignes() { return lignes; }
    public List<String> getMoisColonnes() { return moisColonnes; }
    public long getTotalLignes() { return totalLignes; }
    public int getPage() { return page; }
    public int getTaillePage() { return taillePage; }
    public boolean isColonneTypeProduit() { return colonneTypeProduit; }
    public boolean isColonneProduit() { return colonneProduit; }
    public DetailGlobalMoisDTO getTotaux() { return totaux; }
    public DetailPdvTotauxDTO getTotauxPdv() { return totauxPdv; }
    public List<DetailGlobalMoisDTO> getTotauxParMois() { return totauxParMois; }
}
