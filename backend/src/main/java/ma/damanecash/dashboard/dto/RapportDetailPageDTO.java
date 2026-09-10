package ma.damanecash.dashboard.dto;

import java.util.List;

/**
 * Enveloppe la page de résultats avec des métadonnées de pagination,
 * pour que le frontend sache combien de pages existent au total sans
 * avoir à charger tout le volume d'un coup.
 */
public class RapportDetailPageDTO {
    private List<RapportDetailDTO> lignes;
    private long totalLignes;
    private int page;
    private int taillePage;

    public RapportDetailPageDTO(List<RapportDetailDTO> lignes, long totalLignes, int page, int taillePage) {
        this.lignes = lignes;
        this.totalLignes = totalLignes;
        this.page = page;
        this.taillePage = taillePage;
    }

    public List<RapportDetailDTO> getLignes() { return lignes; }
    public long getTotalLignes() { return totalLignes; }
    public int getPage() { return page; }
    public int getTaillePage() { return taillePage; }
}