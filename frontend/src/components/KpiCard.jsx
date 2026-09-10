import "./KpiCard.css";

function KpiCard({ label, value, trend, trendPositive = true }) {
  return (
    <div className="kpi-card">
      <p className="kpi-label">{label}</p>
      <p className="kpi-value">{value}</p>
      {trend && (
        <p className={`kpi-trend ${trendPositive ? "positive" : "neutral"}`}>
          {trend}
        </p>
      )}
    </div>
  );
}

export default KpiCard;