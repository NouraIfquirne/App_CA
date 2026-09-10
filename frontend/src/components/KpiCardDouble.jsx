import "./KpiCard.css";

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function KpiCardDouble({ label, valeurTtc, valeurHt }) {
  return (
    <div className="kpi-card">
      <p className="kpi-label">{label}</p>
      <p className="kpi-value">{formaterMontant(valeurTtc)}</p>
      <p className="kpi-trend neutral">HT : {formaterMontant(valeurHt)}</p>
    </div>
  );
}

export default KpiCardDouble;