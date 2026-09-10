import { useRef, useState } from "react";
import ReseauRepartitionCharts from "./ReseauRepartitionCharts";
import { exporterElementPng } from "../utils/exportPng";
import "../pages/AnalyseGeographique.css";

function RepartitionAnalyseBlock({
  titre,
  donnees,
  couleur,
  chargement,
  filtres,
  exportPrefix,
}) {
  const exportRef = useRef(null);
  const [exportEnCours, setExportEnCours] = useState(false);
  const liste = donnees ?? [];

  async function exporterGraphiques() {
    if (!exportRef.current || liste.length === 0) return;
    setExportEnCours(true);
    try {
      const nom = `${exportPrefix}_${filtres?.annee ?? ""}_${filtres?.mois ?? ""}.png`;
      await exporterElementPng(exportRef.current, nom);
    } catch (err) {
      console.error("Export PNG:", err);
    } finally {
      setExportEnCours(false);
    }
  }

  return (
    <div ref={exportRef} className="reseau-export-zone">
      <div className="chart-card">
        <div className="reseau-card-header">
          <p className="chart-title">{titre}</p>
          {!chargement && liste.length > 0 && (
            <button
              type="button"
              className="reseau-export-png-btn"
              disabled={exportEnCours}
              onClick={exporterGraphiques}
            >
              {exportEnCours ? "Export..." : "Export PNG"}
            </button>
          )}
        </div>

        {chargement ? (
          <p className="chart-empty">Chargement...</p>
        ) : (
          <ReseauRepartitionCharts
            data={liste}
            couleur={couleur}
            titreBarres={`Top ${liste.length} — CA TTC`}
          />
        )}
      </div>
    </div>
  );
}

export default RepartitionAnalyseBlock;
