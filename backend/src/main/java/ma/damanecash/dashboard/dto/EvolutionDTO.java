package ma.damanecash.dashboard.dto;

import java.math.BigDecimal;

public class EvolutionDTO {

    private String periode;   // ex. "2026-01-15" ou "2026-01"
    private BigDecimal caTtc;

    public EvolutionDTO(String periode, BigDecimal caTtc) {
        this.periode = periode;
        this.caTtc = caTtc;
    }

    public String getPeriode() { return periode; }
    public BigDecimal getCaTtc() { return caTtc; }
}