import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  LabelList,
} from "recharts";
import "./ReseauRepartitionCharts.css";

const PALETTE = [
  "#211E5E",
  "#F5B301",
  "#6B7FE0",
  "#16A34A",
  "#7C3AED",
  "#0EA5E9",
  "#E11D48",
  "#D1D5DB",
];

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function formaterMontantCourt(valeur) {
  if (valeur >= 1_000_000) return `${(valeur / 1_000_000).toFixed(1)} M`;
  if (valeur >= 1_000) return `${(valeur / 1_000).toFixed(0)} k`;
  return String(valeur);
}

function tronquer(texte, max = 22) {
  if (!texte) return "—";
  return texte.length > max ? `${texte.slice(0, max)}…` : texte;
}

function preparerDonneesPie(liste, maxTranches = 6) {
  if (!liste?.length) return [];
  if (liste.length <= maxTranches) return liste;

  const top = liste.slice(0, maxTranches);
  const reste = liste.slice(maxTranches);
  const caAutres = reste.reduce((s, i) => s + Number(i.caTtc ?? 0), 0);
  const trxAutres = reste.reduce((s, i) => s + Number(i.nbTransactions ?? 0), 0);
  const total = liste.reduce((s, i) => s + Number(i.caTtc ?? 0), 0);
  const partAutres = total > 0 ? (caAutres / total) * 100 : 0;

  return [
    ...top,
    {
      libelle: "Autres",
      caTtc: caAutres,
      nbTransactions: trxAutres,
      partPourcentage: partAutres,
    },
  ];
}

function TooltipReseau({ active, payload }) {
  if (!active || !payload?.length) return null;
  const item = payload[0].payload;
  return (
    <div className="reseau-chart-tooltip">
      <p className="reseau-chart-tooltip-title">{item.libelle}</p>
      <p>CA TTC : <strong>{formaterMontant(item.caTtc)}</strong></p>
      <p>Part du CA : <strong>{item.partPourcentage?.toFixed(1) ?? "—"} %</strong></p>
      <p>Transactions : <strong>{item.nbTransactions ?? "—"}</strong></p>
    </div>
  );
}

function ReseauRepartitionCharts({ data, couleur = "#211E5E", titreBarres = "Classement CA TTC" }) {
  const liste = data || [];
  const barres = [...liste].reverse().map((item) => ({
    ...item,
    caTtc: Number(item.caTtc ?? 0),
    libelleCourt: tronquer(item.libelle),
  }));
  const pieData = preparerDonneesPie(liste);
  const hauteurBarres = Math.max(280, barres.length * 34 + 40);

  if (liste.length === 0) {
    return <p className="chart-empty">Aucune donnée pour cette période</p>;
  }

  const totalCa = liste.reduce((s, i) => s + Number(i.caTtc ?? 0), 0);

  return (
    <div className="reseau-charts-layout">
      <div className="reseau-chart-panel reseau-chart-panel-barres">
        <p className="reseau-chart-subtitle">{titreBarres}</p>
        <ResponsiveContainer width="100%" height={hauteurBarres}>
          <BarChart
            layout="vertical"
            data={barres}
            margin={{ top: 8, right: 72, left: 4, bottom: 8 }}
          >
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" horizontal={false} />
            <XAxis
              type="number"
              tick={{ fontSize: 11, fill: "#6B7280" }}
              axisLine={false}
              tickLine={false}
              tickFormatter={formaterMontantCourt}
            />
            <YAxis
              type="category"
              dataKey="libelleCourt"
              width={130}
              tick={{ fontSize: 11, fill: "#374151" }}
              axisLine={false}
              tickLine={false}
            />
            <Tooltip content={<TooltipReseau />} cursor={{ fill: "rgba(33, 30, 94, 0.06)" }} />
            <Bar dataKey="caTtc" fill={couleur} radius={[0, 4, 4, 0]} maxBarSize={26}>
              <LabelList
                dataKey="caTtc"
                position="right"
                formatter={(v) => formaterMontantCourt(v)}
                style={{ fontSize: 10, fill: "#374151", fontWeight: 600 }}
              />
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>

      <div className="reseau-chart-panel reseau-chart-panel-pie">
        <p className="reseau-chart-subtitle">Parts de marché (CA TTC)</p>
        <div className="reseau-pie-wrap">
          <ResponsiveContainer width="100%" height={220}>
            <PieChart>
              <Pie
                data={pieData}
                dataKey="caTtc"
                nameKey="libelle"
                innerRadius={58}
                outerRadius={88}
                paddingAngle={2}
                stroke="none"
              >
                {pieData.map((entry, index) => (
                  <Cell
                    key={entry.libelle}
                    fill={entry.libelle === "Autres" ? "#9CA3AF" : PALETTE[index % PALETTE.length]}
                  />
                ))}
              </Pie>
              <Tooltip content={<TooltipReseau />} />
            </PieChart>
          </ResponsiveContainer>
          <div className="reseau-pie-center">
            <span className="reseau-pie-center-label">Total</span>
            <span className="reseau-pie-center-value">{formaterMontantCourt(totalCa)}</span>
          </div>
        </div>
        <ul className="reseau-pie-legend">
          {pieData.map((entry, index) => (
            <li key={entry.libelle}>
              <span
                className="reseau-legend-dot"
                style={{
                  background: entry.libelle === "Autres" ? "#9CA3AF" : PALETTE[index % PALETTE.length],
                }}
              />
              <span className="reseau-legend-label">{tronquer(entry.libelle, 28)}</span>
              <span className="reseau-legend-pct">{entry.partPourcentage?.toFixed(1)} %</span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}

export default ReseauRepartitionCharts;
