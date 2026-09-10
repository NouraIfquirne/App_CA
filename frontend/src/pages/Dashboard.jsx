import { useEffect, useState } from "react";
import apiClient from "../services/apiClient";
import FilterBar from "../components/FilterBar";
import KpiCard from "../components/KpiCard";
import KpiCardDouble from "../components/KpiCardDouble";
import EvolutionChart from "../components/EvolutionChart";
import RegionChart from "../components/RegionChart";
import TopAgences from "../components/TopAgences";
import "./Dashboard.css";
import { useFiltres } from "../context/FiltresContext";
import { useCache } from "../context/CacheContext"; 

function Dashboard() {
  const { filtres, setFiltres } = useFiltres();
  const [kpi, setKpi] = useState(null);
  const [evolution, setEvolution] = useState([]);
  const [repartitionRegion, setRepartitionRegion] = useState([]);
  const [topAgences, setTopAgences] = useState([]);
  const [chargement, setChargement] = useState(true);

 
const { getCache, setCache } = useCache();

useEffect(() => {
     if (filtres === null) {
      setKpi(null);
      return;
    }
      let annule = false;

  const params = {
    annee: filtres.annee,
    mois: filtres.mois,
    region: filtres.region,
    typeAgence: filtres.typeAgence,
    produit: filtres.produit,
    societe: filtres.societe,
    societeId: filtres.societeId,
    productType: filtres.productType, 
  };

  const cleCache = "dashboard-kpi-" + JSON.stringify(params);
  const donneesEnCache = getCache(cleCache);

  if (donneesEnCache) {
    // Filtres identiques à la dernière visite : on réutilise directement,
    // pas de rechargement visible, pas de nouvel appel API
    setKpi(donneesEnCache.kpi);
    setRepartitionRegion(donneesEnCache.region);
    setTopAgences(donneesEnCache.agences);
    setChargement(false);
    return;
  }

  setChargement(true);

  Promise.all([
    apiClient.get("/dashboard/kpi", { params }),
    apiClient.get("/dashboard/repartition/region", { params: { ...params, limit: 5 } }),
    apiClient.get("/dashboard/repartition/agences", { params: { ...params, limit: 5 } }),
  ]).then(([resKpi, resRegion, resAgences]) => {
    if (annule) return;
    setKpi(resKpi.data);
    setRepartitionRegion(resRegion.data);
    setTopAgences(resAgences.data);
    setChargement(false);

    // On mémorise ce résultat pour la prochaine fois que ces mêmes
    // filtres seront utilisés sur cette page
    setCache(cleCache, { kpi: resKpi.data, region: resRegion.data, agences: resAgences.data });
  });

  return () => { annule = true; };
}, [filtres]);


  // Chargement de l'évolution du CA
  useEffect(() => {
    if (filtres === null) {
      setEvolution([]);
      return;
    }
    let annule = false;

    const maintenant = new Date();
    const annee = filtres.annee ?? maintenant.getFullYear();
    const mois = filtres.mois ?? maintenant.getMonth() + 1;

    apiClient
      .get("/dashboard/evolution", {
        params: {
          annee,
          mois,
          region: filtres.region,
        },
      })
      .then((res) => {
        if (!annule) {
          setEvolution(res.data);
        }
      })
      .catch((err) => {
        console.error("Erreur chargement évolution :", err);
      });

    return () => {
      annule = true;
    };
  }, [filtres]);

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Dashboard</h1>
          <p className="page-subtitle">
            Vue d'ensemble du chiffre d'affaires
          </p>
        </div>
      </div>

      <FilterBar
        
        onChange={setFiltres}
      />

      {filtres === null ? (
        <p className="page-subtitle">Sélectionnez des filtres puis cliquez sur "Chercher".</p>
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

            <KpiCardDouble
              label="Commission"
              valeurTtc={kpi.commissionTotaleTtc}
              valeurHt={kpi.commissionTotaleHt}
            />

            <KpiCardDouble
              label="Reste"
              valeurTtc={kpi.resteTotalTtc}
              valeurHt={kpi.resteTotalHt}
            />

            <KpiCard
              label="Transactions"
              value={kpi.nbTransactions.toLocaleString("fr-FR")}
            />

            <KpiCard
              label="Points de vente actifs"
              value={kpi.nbPointsDeVenteActifs.toLocaleString("fr-FR")}
            />
          </div>

          <EvolutionChart data={evolution} />

          <div className="two-col-row">
            <TopAgences agences={topAgences} />
            <RegionChart data={repartitionRegion} />
          </div>
        </>
      )}
    </div>
  );
}

export default Dashboard;