import { useRef, useState } from "react";
import apiClient from "../services/apiClient";
import FilterBar from "../components/FilterBar";
import KpiCard from "../components/KpiCard";
import KpiCardDouble from "../components/KpiCardDouble";
import EvolutionComparativeChart from "../components/EvolutionComparativeChart";
import { exporterElementPng } from "../utils/exportPng";
import "./Dashboard.css";
import "./AnalyseGeographique.css";
import "../components/EvolutionChart.css";
import { useFiltres } from "../context/FiltresContext";

const MOIS_LABELS = ["Jan", "Fév", "Mar", "Avr", "Mai", "Jun", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc"];
const ANNEE_ACTUELLE = new Date().getFullYear();
const ANNEES_DISPONIBLES = [ANNEE_ACTUELLE - 1, ANNEE_ACTUELLE];

function defautComparatif() {
  return {
    mode: "mois",
    anneeA: ANNEE_ACTUELLE,
    moisA: new Date().getMonth() + 1,
    anneeB: ANNEE_ACTUELLE,
    moisB: Math.max(1, new Date().getMonth()),
    anneeX: ANNEE_ACTUELLE - 1,
    anneeY: ANNEE_ACTUELLE,
  };
}

function FiltresComparatifTemporel({ brouillon, onChange }) {
  function modifier(champ, valeur) {
    onChange({ ...brouillon, [champ]: valeur });
  }

  return (
    <div className="temporel-comparatif-filtres">
      <div className="filter-group">
        <label>Comparaison</label>
        <div className="evo-comp-toggle">
          <button
            type="button"
            className={brouillon.mode === "mois" ? "actif" : ""}
            onClick={() => modifier("mode", "mois")}
          >
            Deux mois
          </button>
          <button
            type="button"
            className={brouillon.mode === "annee" ? "actif" : ""}
            onClick={() => modifier("mode", "annee")}
          >
            Deux années
          </button>
        </div>
      </div>

      {brouillon.mode === "mois" ? (
        <>
          <div className="filter-group">
            <label>Période A</label>
            <div className="evo-comp-paire">
              <select
                value={brouillon.anneeA}
                onChange={(e) => modifier("anneeA", Number(e.target.value))}
              >
                {ANNEES_DISPONIBLES.map((a) => (
                  <option key={a} value={a}>{a}</option>
                ))}
              </select>
              <select
                value={brouillon.moisA}
                onChange={(e) => modifier("moisA", Number(e.target.value))}
              >
                {MOIS_LABELS.map((l, i) => (
                  <option key={l} value={i + 1}>{l}</option>
                ))}
              </select>
            </div>
          </div>
          <div className="filter-group">
            <label>Période B</label>
            <div className="evo-comp-paire">
              <select
                value={brouillon.anneeB}
                onChange={(e) => modifier("anneeB", Number(e.target.value))}
              >
                {ANNEES_DISPONIBLES.map((a) => (
                  <option key={a} value={a}>{a}</option>
                ))}
              </select>
              <select
                value={brouillon.moisB}
                onChange={(e) => modifier("moisB", Number(e.target.value))}
              >
                {MOIS_LABELS.map((l, i) => (
                  <option key={l} value={i + 1}>{l}</option>
                ))}
              </select>
            </div>
          </div>
        </>
      ) : (
        <>
          <div className="filter-group">
            <label>Année A</label>
            <select
              value={brouillon.anneeX}
              onChange={(e) => modifier("anneeX", Number(e.target.value))}
            >
              {ANNEES_DISPONIBLES.map((a) => (
                <option key={a} value={a}>{a}</option>
              ))}
            </select>
          </div>
          <div className="filter-group">
            <label>Année B</label>
            <select
              value={brouillon.anneeY}
              onChange={(e) => modifier("anneeY", Number(e.target.value))}
            >
              {ANNEES_DISPONIBLES.map((a) => (
                <option key={a} value={a}>{a}</option>
              ))}
            </select>
          </div>
        </>
      )}
    </div>
  );
}

function AnalyseTemporelle() {
  const { filtres, setFiltres } = useFiltres();
  const exportComparatifRef = useRef(null);

  const [brouillonComparatif, setBrouillonComparatif] = useState(defautComparatif);
  const [comparatifActif, setComparatifActif] = useState(null);
  const [kpi, setKpi] = useState(null);
  const [chargement, setChargement] = useState(false);
  const [exportEnCours, setExportEnCours] = useState(false);

  function handleFiltresChange(nouveauxFiltres) {
    if (nouveauxFiltres === null) {
      setFiltres(null);
      setComparatifActif(null);
      setKpi(null);
      setBrouillonComparatif(defautComparatif());
      return;
    }

    setFiltres(nouveauxFiltres);
    setComparatifActif({ ...brouillonComparatif });
    setChargement(true);

    const params = {
      annee: nouveauxFiltres.annee,
      mois: nouveauxFiltres.mois,
      region: nouveauxFiltres.region,
      typeAgence: nouveauxFiltres.typeAgence,
      produit: nouveauxFiltres.produit,
      societe: nouveauxFiltres.societe,
      societeId: nouveauxFiltres.societeId,
      productType: nouveauxFiltres.productType,
    };

    apiClient
      .get("/dashboard/kpi", { params })
      .then((res) => {
        setKpi(res.data);
        setChargement(false);
      })
      .catch((err) => {
        console.error("Erreur KPI :", err);
        setChargement(false);
      });
  }

  async function exporterComparatif() {
    if (!exportComparatifRef.current || !comparatifActif) return;
    setExportEnCours(true);
    try {
      const suffixe = comparatifActif.mode === "mois"
        ? `${comparatifActif.anneeA}-${comparatifActif.moisA}_vs_${comparatifActif.anneeB}-${comparatifActif.moisB}`
        : `${comparatifActif.anneeX}_vs_${comparatifActif.anneeY}`;
      await exporterElementPng(exportComparatifRef.current, `temporel_comparatif_${suffixe}.png`);
    } catch (err) {
      console.error("Export PNG:", err);
    } finally {
      setExportEnCours(false);
    }
  }

  const rechercheActive = filtres !== null && comparatifActif !== null;

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Analyse temporelle</h1>
          <p className="page-subtitle">
            Évolution du chiffre d'affaires dans le temps
          </p>
        </div>
      </div>

      <FilterBar
        onChange={handleFiltresChange}
        avantActions={(
          <FiltresComparatifTemporel
            brouillon={brouillonComparatif}
            onChange={setBrouillonComparatif}
          />
        )}
      />

      {!rechercheActive ? (
        <p className="page-subtitle">
          Choisissez les périodes à comparer et les filtres, puis cliquez sur <strong>Chercher</strong>.
        </p>
      ) : chargement || !kpi ? (
        <p className="page-subtitle">Chargement...</p>
      ) : (
        <>
          <div className="kpi-row">
            <KpiCardDouble
              label="Chiffre d'affaires"
              valeurTtc={kpi.caTotalTtc}
              valeurHt={kpi.caTotalHt}
            />
            <KpiCard
              label="Transactions"
              value={kpi.nbTransactions.toLocaleString("fr-FR")}
            />
            <KpiCard
              label="Ticket moyen"
              value={
                kpi.nbTransactions > 0
                  ? (kpi.caTotalTtc / kpi.nbTransactions).toLocaleString("fr-FR", {
                      maximumFractionDigits: 2,
                    }) + " MAD"
                  : "—"
              }
            />
            <KpiCard
              label="Points de vente actifs"
              value={kpi.nbPointsDeVenteActifs.toLocaleString("fr-FR")}
            />
          </div>

          <div ref={exportComparatifRef} className="reseau-export-zone">
            <div className="chart-card">
              <div className="reseau-card-header">
                <p className="chart-title">Comparaison temporelle</p>
                <button
                  type="button"
                  className="reseau-export-png-btn"
                  disabled={exportEnCours}
                  onClick={exporterComparatif}
                >
                  {exportEnCours ? "Export..." : "Export PNG"}
                </button>
              </div>
              <EvolutionComparativeChart
                actif={rechercheActive}
                comparatif={comparatifActif}
                filtres={filtres}
              />
            </div>
          </div>
        </>
      )}
    </div>
  );
}

export default AnalyseTemporelle;
