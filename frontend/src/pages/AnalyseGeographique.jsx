import { useEffect, useState } from "react";
import apiClient from "../services/apiClient";
import { useFiltres } from "../context/FiltresContext";
import { useCache } from "../context/CacheContext";
import FilterBar from "../components/FilterBar";
import RepartitionAnalyseBlock from "../components/RepartitionAnalyseBlock";
import { buildRepartitionParams } from "../utils/rapportParams";
import "./Dashboard.css";
import "./AnalyseGeographique.css";

const ONGLETS = [
  { cle: "region", label: "Responsables régionaux", couleur: "#211E5E", axe: "region" },
  { cle: "villes", label: "Villes", couleur: "#F5B301", axe: "villes" },
  { cle: "types", label: "Types d'agence", couleur: "#16A34A", axe: "types-agence" },
  { cle: "agences", label: "Agences", couleur: "#7C3AED", axe: "agences" },
];

function AnalyseGeographique() {
  const { filtres, setFiltres } = useFiltres();
  const { getCache, setCache } = useCache();

  const [ongletActif, setOngletActif] = useState("region");
  const [donnees, setDonnees] = useState([]);
  const [chargement, setChargement] = useState(false);

  useEffect(() => {
    if (filtres === null) {
      setDonnees([]);
      setChargement(false);
      return;
    }

    let annule = false;
    const onglet = ONGLETS.find((o) => o.cle === ongletActif);
    const params = buildRepartitionParams(filtres, 20);
    const cleCache = `reseau-${onglet.axe}-` + JSON.stringify(params);
    const enCache = getCache(cleCache);

    if (enCache) {
      setDonnees(enCache);
      setChargement(false);
      return;
    }

    setChargement(true);

    apiClient
      .get(`/dashboard/repartition/${onglet.axe}`, { params })
      .then((res) => {
        if (annule) return;
        setDonnees(res.data);
        setChargement(false);
        setCache(cleCache, res.data);
      })
      .catch((err) => {
        console.error("Erreur chargement réseau :", err);
        setChargement(false);
      });

    return () => { annule = true; };
  }, [filtres, ongletActif]);

  const onglet = ONGLETS.find((o) => o.cle === ongletActif);

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Analyse du Réseau</h1>
          <p className="page-subtitle">
            Répartition, évolution et performance du réseau (graphiques interactifs)
          </p>
        </div>
      </div>

      <FilterBar onChange={setFiltres} />

      {filtres === null ? (
        <p className="page-subtitle">
          Sélectionnez des filtres puis cliquez sur <strong>Chercher</strong>.
        </p>
      ) : (
        <>
          <div className="onglets-reseau">
            {ONGLETS.map((o) => (
              <button
                key={o.cle}
                type="button"
                className={`onglet-btn ${ongletActif === o.cle ? "actif" : ""}`}
                style={
                  ongletActif === o.cle
                    ? { background: o.couleur, borderColor: o.couleur }
                    : { borderColor: o.couleur, color: o.couleur }
                }
                onClick={() => setOngletActif(o.cle)}
              >
                {o.label}
              </button>
            ))}
          </div>

          <RepartitionAnalyseBlock
            titre={onglet.label}
            donnees={donnees}
            couleur={onglet.couleur}
            chargement={chargement}
            filtres={filtres}
            exportPrefix={`reseau_${onglet.cle}`}
          />
        </>
      )}
    </div>
  );
}

export default AnalyseGeographique;
