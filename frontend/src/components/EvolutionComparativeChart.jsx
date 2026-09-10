import { useEffect, useState } from "react";
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer,
} from "recharts";
import apiClient from "../services/apiClient";
import "./EvolutionChart.css";

const MOIS_LABELS = ["Jan", "Fév", "Mar", "Avr", "Mai", "Jun", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc"];

function formaterMontant(v) {
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(v) + " MAD";
}

function paramsEvolution(filtres, annee, mois) {
  return {
    annee,
    mois,
    region: filtres?.region,
    typeAgence: filtres?.typeAgence,
    produit: filtres?.produit,
    productType: filtres?.productType,
    societe: filtres?.societe,
    societeId: filtres?.societeId,
  };
}

function EvolutionComparativeChart({ actif, comparatif, filtres }) {
  const [donnees, setDonnees] = useState([]);
  const [chargement, setChargement] = useState(false);

  const mode = comparatif?.mode ?? "mois";
  const anneeA = comparatif?.anneeA;
  const moisA = comparatif?.moisA;
  const anneeB = comparatif?.anneeB;
  const moisB = comparatif?.moisB;
  const anneeX = comparatif?.anneeX;
  const anneeY = comparatif?.anneeY;

  useEffect(() => {
    if (!actif || !comparatif) {
      setDonnees([]);
      setChargement(false);
      return;
    }

    let annule = false;
    setChargement(true);

    if (mode === "mois") {
      Promise.all([
        apiClient.get("/dashboard/evolution", { params: paramsEvolution(filtres, anneeA, moisA) }),
        apiClient.get("/dashboard/evolution", { params: paramsEvolution(filtres, anneeB, moisB) }),
      ])
        .then(([resA, resB]) => {
          if (annule) return;
          const nbJours = Math.max(resA.data.length, resB.data.length, 31);
          const fusion = [];
          for (let i = 0; i < nbJours; i++) {
            fusion.push({
              libelle: i + 1,
              caA: resA.data[i]?.caTtc ?? null,
              caB: resB.data[i]?.caTtc ?? null,
            });
          }
          setDonnees(fusion);
          setChargement(false);
        })
        .catch((err) => {
          console.error("Erreur comparaison mois :", err);
          if (!annule) setChargement(false);
        });
    } else {
      Promise.all([
        apiClient.get("/dashboard/evolution-mensuelle", { params: { annee: anneeX } }),
        apiClient.get("/dashboard/evolution-mensuelle", { params: { annee: anneeY } }),
      ])
        .then(([resX, resY]) => {
          if (annule) return;
          const fusion = MOIS_LABELS.map((label, index) => {
            const mois = index + 1;
            const ligneX = resX.data.find((d) => d.mois === mois);
            const ligneY = resY.data.find((d) => d.mois === mois);
            return { libelle: label, caA: ligneX?.caTtc ?? null, caB: ligneY?.caTtc ?? null };
          });
          setDonnees(fusion);
          setChargement(false);
        })
        .catch((err) => {
          console.error("Erreur comparaison années :", err);
          if (!annule) setChargement(false);
        });
    }

    return () => { annule = true; };
  }, [actif, comparatif, filtres, mode, anneeA, moisA, anneeB, moisB, anneeX, anneeY]);

  const libelleA = mode === "mois"
    ? `${MOIS_LABELS[(moisA ?? 1) - 1]} ${anneeA}`
    : `${anneeX}`;
  const libelleB = mode === "mois"
    ? `${MOIS_LABELS[(moisB ?? 1) - 1]} ${anneeB}`
    : `${anneeY}`;

  return (
    <>
      <p className="chart-title">
        {mode === "mois" ? "Comparaison de deux mois" : "Comparaison de deux années"}
      </p>

      {chargement ? (
        <p className="chart-empty">Chargement...</p>
      ) : (
        <ResponsiveContainer width="100%" height={260}>
          <LineChart data={donnees} margin={{ top: 10, right: 20, left: 0, bottom: 0 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" vertical={false} />
            <XAxis dataKey="libelle" tick={{ fontSize: 11, fill: "#6B7280" }} axisLine={false} tickLine={false} />
            <YAxis tick={{ fontSize: 11, fill: "#6B7280" }} axisLine={false} tickLine={false} />
            <Tooltip formatter={(value) => formaterMontant(value)} />
            <Legend />
            <Line
              type="monotone" dataKey="caA" name={libelleA}
              stroke="#211E5E" strokeWidth={2.5} dot={false} connectNulls
            />
            <Line
              type="monotone" dataKey="caB" name={libelleB}
              stroke="#F5B301" strokeWidth={2.5} dot={false} connectNulls
            />
          </LineChart>
        </ResponsiveContainer>
      )}
    </>
  );
}

export default EvolutionComparativeChart;
