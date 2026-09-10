import { useEffect, useState } from "react";
import apiClient from "../services/apiClient";
import "./Dashboard.css";
import "./Comparaison.css";
import MultiSelectDropdown from "../components/MultiSelectDropdown";

const MOIS_LABELS = ["Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"];
const ANNEE_ACTUELLE = new Date().getFullYear();

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur);
}

function formaterPct(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  const signe = valeur >= 0 ? "+" : "";
  return `${signe}${valeur.toFixed(1)}%`;
}

function couleurPct(valeur) {
  if (valeur === undefined || valeur === null) return "#9CA3AF";
  return valeur >= 0 ? "#16A34A" : "#DC2626";
}

function Comparaison() {
  const anneeA = ANNEE_ACTUELLE - 1;
  const [moisA, setMoisA] = useState(new Date().getMonth() + 1);
  const anneeB = ANNEE_ACTUELLE;
  const [moisB, setMoisB] = useState(new Date().getMonth() + 1);
  const [cumule, setCumule] = useState(true);
  const [region, setRegion] = useState("");
  const [regions, setRegions] = useState([]);
  const [lignes, setLignes] = useState(null);
  const [chargement, setChargement] = useState(false);
  const [exportEnCours, setExportEnCours] = useState(false);
  const [groupBy, setGroupBy] = useState("product_type");
  const [produitsChoisis, setProduitsChoisis] = useState([]);
  const [optionsProduits, setOptionsProduits] = useState({ produits: [], productTypes: [] });

  const paramsComparaison = {
    anneeA,
    moisA,
    anneeB,
    moisB,
    cumule,
    region: region || undefined,
    groupBy,
    produits: produitsChoisis.length > 0 ? produitsChoisis : undefined,
  };

  useEffect(() => {
    apiClient.get("/dashboard/filtres").then((res) => {
      setRegions(res.data.regions);
      setOptionsProduits({ produits: res.data.produits, productTypes: res.data.productTypes });
    });
  }, []);

  function changerGroupBy(nouvelAxe) {
    setGroupBy(nouvelAxe);
    setProduitsChoisis([]);
  }

  function comparer() {
    setChargement(true);
    apiClient
      .get("/dashboard/comparaison-produits", {
        params: paramsComparaison,
        paramsSerializer: { indexes: null },
      })
      .then((res) => {
        setLignes(res.data);
        setChargement(false);
      });
  }

  async function exporterExcel() {
    setExportEnCours(true);
    try {
      const reponse = await apiClient.get("/dashboard/comparaison-produits/export-excel", {
        params: paramsComparaison,
        paramsSerializer: { indexes: null },
        responseType: "blob",
      });

      const blobUrl = window.URL.createObjectURL(new Blob([reponse.data]));
      const lien = document.createElement("a");
      lien.href = blobUrl;
      lien.download = `Comparaison_${anneeA}_${MOIS_LABELS[moisA - 1]}_vs_${anneeB}_${MOIS_LABELS[moisB - 1]}.xlsx`;
      document.body.appendChild(lien);
      lien.click();
      lien.remove();
      window.URL.revokeObjectURL(blobUrl);
    } finally {
      setExportEnCours(false);
    }
  }

  function calculerTotal(cle) {
    return lignes.reduce((somme, l) => somme + (Number(l[cle]) || 0), 0);
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Comparaison</h1>
          <p className="page-subtitle">Comparaison annuelle cumulée par type de produit</p>
        </div>
      </div>

      <div className="filter-bar">
        <div className="filter-group">
          <label>Année:</label>
          <div className="filter-static-value">{anneeA}</div>
        </div>
        <div className="filter-group">
          <label>Mois:</label>
          <select value={moisA} onChange={(e) => setMoisA(Number(e.target.value))}>
            {MOIS_LABELS.map((label, index) => <option key={index} value={index + 1}>{label}</option>)}
          </select>
        </div>

        <div className="filter-group">
          <label>Année:</label>
          <div className="filter-static-value">{anneeB}</div>
        </div>
        <div className="filter-group">
          <label>Mois:</label>
          <select value={moisB} onChange={(e) => setMoisB(Number(e.target.value))}>
            {MOIS_LABELS.map((label, index) => <option key={index} value={index + 1}>{label}</option>)}
          </select>
        </div>

        <div className="filter-group filter-checkbox">
          <label>
            <input type="checkbox" checked={cumule} onChange={(e) => setCumule(e.target.checked)} />
            &nbsp;Cumul depuis janvier
          </label>
        </div>

        <div className="filter-group">
          <label>Responsable régional</label>
          <select value={region} onChange={(e) => setRegion(e.target.value)}>
            <option value="">Tous</option>
            {regions.map((r) => <option key={r} value={r}>{r}</option>)}
          </select>
        </div>

        <div className="filter-group">
          <label>Regrouper par</label>
          <select value={groupBy} onChange={(e) => changerGroupBy(e.target.value)}>
            <option value="product_type">Type de produit</option>
            <option value="produit">Produit détaillé</option>
          </select>
        </div>

        <MultiSelectDropdown
          label={groupBy === "produit" ? "Produits" : "Types de produit"}
          options={groupBy === "produit" ? optionsProduits.produits : optionsProduits.productTypes}
          valeursChoisies={produitsChoisis}
          onChange={setProduitsChoisis}
        />
        <button className="filter-btn" onClick={comparer}>Comparer</button>
        {lignes && (
          <button
            className="filter-btn filter-btn-reset"
            onClick={exporterExcel}
            disabled={exportEnCours}
          >
            {exportEnCours ? "Export..." : "Exporter Excel"}
          </button>
        )}
      </div>

      {lignes === null ? (
        <p className="page-subtitle">Choisissez une année, un mois de cumul et cliquez sur "Comparer".</p>
      ) : chargement ? (
        <p className="page-subtitle">Chargement...</p>
      ) : (
        <div className="chart-card">
          <p className="chart-title">
            {cumule ? "Cumul jusqu'à " : ""}{MOIS_LABELS[moisA - 1]} {anneeA} vs {cumule ? "Cumul jusqu'à " : ""}{MOIS_LABELS[moisB - 1]} {anneeB}
          </p>
          <div className="comparaison-table-wrapper">
            <table className="comparaison-table">
              <thead>
                <tr>
                  <th rowSpan={2}>{groupBy === "produit" ? "Produit" : "Type de produit"}</th>
                  <th colSpan={4} className="groupe-n1">{anneeA} - {MOIS_LABELS[moisA - 1]}</th>
                  <th colSpan={4} className="groupe-n">{anneeB} - {MOIS_LABELS[moisB - 1]}</th>
                  <th colSpan={3} className="groupe-evo">Évolution</th>
                </tr>
                <tr>
                  <th className="groupe-n1">Trx</th>
                  <th className="groupe-n1">Volume</th>
                  <th className="groupe-n1">CA HT</th>
                  <th className="groupe-n1">Pts vente</th>
                  <th className="groupe-n">Trx</th>
                  <th className="groupe-n">Volume</th>
                  <th className="groupe-n">CA HT</th>
                  <th className="groupe-n">Pts vente</th>
                  <th className="groupe-evo">Trx</th>
                  <th className="groupe-evo">Volume</th>
                  <th className="groupe-evo">CA HT</th>
                </tr>
              </thead>

              <tbody>
                {lignes.map((l) => (
                  <tr key={l.produit}>
                    <td className="libelle-cell">{l.produit}</td>

                    <td className="num">{formaterMontant(l.nbTransactionsN1)}</td>
                    <td className="num">{formaterMontant(l.volumeN1)}</td>
                    <td className="num">{formaterMontant(l.caHtN1)}</td>
                    <td className="num">{formaterMontant(l.nbPointsVenteN1)}</td>

                    <td className="num">{formaterMontant(l.nbTransactionsN)}</td>
                    <td className="num">{formaterMontant(l.volumeN)}</td>
                    <td className="num">{formaterMontant(l.caHtN)}</td>
                    <td className="num">{formaterMontant(l.nbPointsVenteN)}</td>

                    <td className="num" style={{ color: couleurPct(l.evolutionTransactionsPct) }}>
                      {formaterPct(l.evolutionTransactionsPct)}
                    </td>
                    <td className="num" style={{ color: couleurPct(l.evolutionVolumePct) }}>
                      {formaterPct(l.evolutionVolumePct)}
                    </td>
                    <td className="num" style={{ color: couleurPct(l.evolutionCaHtPct) }}>
                      {formaterPct(l.evolutionCaHtPct)}
                    </td>
                  </tr>
                ))}

                <tr className="ligne-total">
                  <td className="libelle-cell">TOTAL</td>

                  <td className="num">{formaterMontant(calculerTotal("nbTransactionsN1"))}</td>
                  <td className="num">{formaterMontant(calculerTotal("volumeN1"))}</td>
                  <td className="num">{formaterMontant(calculerTotal("caHtN1"))}</td>
                  <td className="num">{formaterMontant(calculerTotal("nbPointsVenteN1"))}</td>

                  <td className="num">{formaterMontant(calculerTotal("nbTransactionsN"))}</td>
                  <td className="num">{formaterMontant(calculerTotal("volumeN"))}</td>
                  <td className="num">{formaterMontant(calculerTotal("caHtN"))}</td>
                  <td className="num">{formaterMontant(calculerTotal("nbPointsVenteN"))}</td>

                  <td className="num">—</td>
                  <td className="num">—</td>
                  <td className="num">—</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}

export default Comparaison;
