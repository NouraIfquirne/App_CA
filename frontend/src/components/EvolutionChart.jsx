import {
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import "./EvolutionChart.css";

function EvolutionChart({ data }) {
  // Adapte les champs venant de l'API (periode, caTtc) au format attendu par le graphique
  const donneesGraphique = (data || []).map((d) => ({
    jour: d.periode?.slice(-2), // affiche juste le jour (ex. "15") sur l'axe
    ca: d.caTtc,
  }));

  return (
    <div className="chart-card">
      <p className="chart-title">Évolution du chiffre d'affaires</p>
      {donneesGraphique.length === 0 ? (
        <p className="chart-empty">Aucune donnée pour cette période</p>
      ) : (
        <ResponsiveContainer width="100%" height={220}>
          <AreaChart data={donneesGraphique} margin={{ top: 10, right: 10, left: 0, bottom: 0 }}>
            <defs>
              <linearGradient id="colorCa" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor="#211E5E" stopOpacity={0.25} />
                <stop offset="95%" stopColor="#211E5E" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" vertical={false} />
            <XAxis dataKey="jour" tick={{ fontSize: 11, fill: "#6B7280" }} axisLine={false} tickLine={false} />
            <YAxis tick={{ fontSize: 11, fill: "#6B7280" }} axisLine={false} tickLine={false} />
            <Tooltip formatter={(value) => [`${value.toLocaleString("fr-FR")} MAD`, "CA TTC"]} />
            <Area type="monotone" dataKey="ca" stroke="#211E5E" strokeWidth={2.5} fill="url(#colorCa)" />
          </AreaChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}

export default EvolutionChart;