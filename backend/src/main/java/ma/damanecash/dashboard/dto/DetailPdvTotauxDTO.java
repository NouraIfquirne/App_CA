package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class DetailPdvTotauxDTO {
    private long nbrTrx;
    private BigDecimal flux;
    private BigDecimal caHt;
    private BigDecimal caTtc;

    public DetailPdvTotauxDTO(long nbrTrx, BigDecimal flux, BigDecimal caHt, BigDecimal caTtc) {
        this.nbrTrx = nbrTrx;
        this.flux = flux;
        this.caHt = caHt;
        this.caTtc = caTtc;
    }

    public long getNbrTrx() { return nbrTrx; }
    public BigDecimal getFlux() { return flux; }
    public BigDecimal getCaHt() { return caHt; }
    public BigDecimal getCaTtc() { return caTtc; }
}
