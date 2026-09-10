import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from "recharts";
import "./RegionChart.css";

const COLORS = ["#211E5E", "#F5B301", "#6B7FE0", "#D1D5DB", "#8B93C4"];

function RegionChart({ data }) {
  const donnees = data || [];

  return (
    <div className="chart-card region-card">
      <p className="chart-title">Répartition par responsable régional</p>
      {donnees.length === 0 ? (
        <p className="chart-empty">Aucune donnée pour cette période</p>
      ) : (
        <div className="region-content">
          <ResponsiveContainer width={140} height={140}>
            <PieChart>
              <Pie data={donnees} dataKey="caTtc" nameKey="libelle" innerRadius={45} outerRadius={65} paddingAngle={2}>
                {donnees.map((entry, index) => (
                  <Cell key={entry.libelle} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip formatter={(value) => `${value.toLocaleString("fr-FR")} MAD`} />
            </PieChart>
          </ResponsiveContainer>

          <ul className="region-legend">
            {donnees.map((entry, index) => (
              <li key={entry.libelle}>
                <span className="legend-dot" style={{ background: COLORS[index % COLORS.length] }} />
                <span className="legend-label">{entry.libelle}</span>
                <span className="legend-value">{entry.partPourcentage?.toFixed(1)} %</span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}

export default RegionChart;