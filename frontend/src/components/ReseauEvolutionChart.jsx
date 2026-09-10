import { useEffect, useState } from "react";
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";
import apiClient from "../services/apiClient";
import { buildEvolutionParams } from "../utils/rapportParams";
import "./ReseauEvolutionChart.css";

const SERIES_COLORS = ["#211E5E", "#F5B301", "#6B7FE0", "#16A34A", "#7C3AED"];

const CONFIG_ONGLET = {
  region: { param: "region", titre: "Évolution journalière — top 5 responsables régionaux" },
  villes: { param: "ville", titre: "Évolution journalière — top 5 villes" },
  types: { param: "typeAgence", titre: "Évolution journalière — top 5 types d'agence" },
  agences: { param: "agence", titre: "Évolution journalière — top 5 agences" },
  familles: { param: "familleProduit", titre: "Évolution journalière — top 5 familles de produit" },
  produits: { param: "produit", titre: "Évolution journalière — top 5 produits" },
};

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function tronquer(texte, max = 18) {
  if (!texte) return "—";
  return texte.length > max ? `${texte.slice(0, max)}…` : texte;
}

function fusionnerSeries(reponses, labels) {
  const mapJours = new Map();

  reponses.forEach((points, index) => {
    const label = labels[index];
    points.forEach((p) => {
      const jour = p.periode?.slice(-2) ?? p.periode;
      if (!mapJours.has(jour)) {
        mapJours.set(jour, { jour });
      }
      mapJours.get(jour)[label] = Number(p.caTtc ?? 0);
    });
  });

  return [...mapJours.values()].sort((a, b) => Number(a.jour) - Number(b.jour));
}

function TooltipEvolution({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  return (
    <div className="reseau-chart-tooltip">
      <p className="reseau-chart-tooltip-title">Jour {label}</p>
      {payload.map((entry) => (
        <p key={entry.name}>
          {entry.name} : <strong>{formaterMontant(entry.value)}</strong>
        </p>
      ))}
    </div>
  );
}

function ReseauEvolutionChart({ filtres, ongletCle, donneesRepartition }) {
  const [seriesLabels, setSeriesLabels] = useState([]);
  const [chartData, setChartData] = useState([]);
  const [chargement, setChargement] = useState(false);
  const [erreur, setErreur] = useState(null);

  useEffect(() => {
    const baseParams = buildEvolutionParams(filtres);
    if (!baseParams) {
      setChartData([]);
      setSeriesLabels([]);
      return;
    }

    let annule = false;
    setChargement(true);
    setErreur(null);

    const config = CONFIG_ONGLET[ongletCle];
    let labels = [];
    let requetes = [];

    if (config && donneesRepartition?.length > 0) {
      labels = donneesRepartition.slice(0, 5).map((d) => d.libelle);
      requetes = labels.map((libelle) =>
        apiClient.get("/dashboard/evolution", {
          params: { ...baseParams, [config.param]: libelle },
        })
      );
    } else {
      labels = ["Réseau"];
      const params = {
        ...baseParams,
        region: filtres.region,
        typeAgence: filtres.typeAgence,
      };
      requetes = [apiClient.get("/dashboard/evolution", { params })];
    }

    Promise.all(requetes)
      .then((responses) => {
        if (annule) return;
        const donnees = fusionnerSeries(
          responses.map((r) => r.data ?? []),
          labels
        );
        setSeriesLabels(labels);
        setChartData(donnees);
        setChargement(false);
      })
      .catch((err) => {
        if (annule) return;
        console.error("Erreur évolution réseau:", err);
        setErreur("Impossible de charger l'évolution journalière.");
        setChargement(false);
      });

    return () => { annule = true; };
  }, [filtres, ongletCle, donneesRepartition]);

  if (!filtres?.annee || !filtres?.mois) {
    return (
      <p className="chart-empty reseau-evolution-hint">
        L'évolution journalière est disponible en mode mois / année.
      </p>
    );
  }

  const titre = CONFIG_ONGLET[ongletCle]?.titre ?? "Évolution journalière du CA TTC";

  return (
    <div className="reseau-evolution-block">
      <p className="reseau-chart-subtitle">{titre}</p>
      {chargement ? (
        <p className="chart-empty">Chargement de la courbe...</p>
      ) : erreur ? (
        <p className="chart-empty">{erreur}</p>
      ) : chartData.length === 0 ? (
        <p className="chart-empty">Aucune donnée d'évolution pour cette période</p>
      ) : (
        <ResponsiveContainer width="100%" height={260}>
          <LineChart data={chartData} margin={{ top: 8, right: 16, left: 0, bottom: 4 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" vertical={false} />
            <XAxis
              dataKey="jour"
              tick={{ fontSize: 11, fill: "#6B7280" }}
              axisLine={false}
              tickLine={false}
              label={{ value: "Jour du mois", position: "insideBottom", offset: -2, fontSize: 11, fill: "#9CA3AF" }}
            />
            <YAxis
              tick={{ fontSize: 11, fill: "#6B7280" }}
              axisLine={false}
              tickLine={false}
              tickFormatter={(v) => (v >= 1000 ? `${(v / 1000).toFixed(0)}k` : v)}
            />
            <Tooltip content={<TooltipEvolution />} />
            <Legend
              wrapperStyle={{ fontSize: 11 }}
              formatter={(value) => tronquer(value, 24)}
            />
            {seriesLabels.map((label, index) => (
              <Line
                key={label}
                type="monotone"
                dataKey={label}
                name={label}
                stroke={SERIES_COLORS[index % SERIES_COLORS.length]}
                strokeWidth={2.5}
                dot={false}
                activeDot={{ r: 4 }}
              />
            ))}
          </LineChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}

export default ReseauEvolutionChart;
