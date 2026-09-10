import { useEffect, useState } from "react";

import apiClient from "../services/apiClient";

import { useFiltres } from "../context/FiltresContext";

import FilterBar from "../components/FilterBar";

import RapportTable from "../components/RapportTable";

import { buildRapportParams } from "../utils/rapportParams";

import "./Dashboard.css";

import "./Rapports.css";



const AXES_REGROUPEMENT = [

  { valeur: "date_jour", label: "Jour" },

  { valeur: "mois", label: "Mois" },

  { valeur: "agence_nom", label: "Agence" },

  { valeur: "region", label: "Responsable régional" },

  { valeur: "ville", label: "Ville" },

  { valeur: "produit", label: "Produit" },

  { valeur: "product_type", label: "Type de produit" },

  { valeur: "type_agence", label: "Type d'agence" },

  { valeur: "Company_Name", label: "Société" },

];



function Rapports() {

  const { filtres, setFiltres } = useFiltres();

  const [groupBy, setGroupBy] = useState("produit");

  const [lignes, setLignes] = useState([]);

  const [chargement, setChargement] = useState(false);

  const [exportEnCours, setExportEnCours] = useState(false);



  const params = buildRapportParams(filtres);



  useEffect(() => {

    if (!params) {

      setLignes([]);

      setChargement(false);

      return;

    }

    let annule = false;

    setChargement(true);



    apiClient.get("/dashboard/rapport", { params: { ...params, groupBy } }).then((res) => {

      if (annule) return;

      setLignes(res.data);

      setChargement(false);

    }).catch(() => {

      if (!annule) setChargement(false);

    });



    return () => { annule = true; };

  }, [filtres, groupBy]);



  async function exporter(format) {

    if (!params) return;

    setExportEnCours(true);

    try {

      const reponse = await apiClient.get(`/dashboard/rapport/export-${format}`, {

        params: { ...params, groupBy },

        responseType: "blob",

      });



      const blobUrl = window.URL.createObjectURL(new Blob([reponse.data]));

      const lien = document.createElement("a");

      lien.href = blobUrl;

      lien.download = `rapport_${groupBy}.${format === "excel" ? "xlsx" : "csv"}`;

      document.body.appendChild(lien);

      lien.click();

      lien.remove();

      window.URL.revokeObjectURL(blobUrl);

    } finally {

      setExportEnCours(false);

    }

  }



  return (

    <div className="page">

      <div className="page-header">

        <div>

          <h1>Rapports</h1>

          <p className="page-subtitle">Rapports agrégés — sans détail transactionnel</p>

        </div>

      </div>



      <FilterBar onChange={setFiltres} avecModePeriode />



      <div className="rapports-controles">

        <div className="filter-group">

          <label>Regrouper par</label>

          <select value={groupBy} onChange={(e) => setGroupBy(e.target.value)}>

            {AXES_REGROUPEMENT.map((a) => (

              <option key={a.valeur} value={a.valeur}>{a.label}</option>

            ))}

          </select>

        </div>



        <div className="rapports-export-btns">

          <button disabled={exportEnCours || !params} onClick={() => exporter("csv")}>

            Exporter CSV

          </button>

          <button disabled={exportEnCours || !params} onClick={() => exporter("excel")}>

            Exporter Excel

          </button>

        </div>

      </div>



      {filtres === null ? (

        <p className="page-subtitle">

          Sélectionnez des filtres puis cliquez sur "Chercher".

        </p>

      ) : (

        <div className="chart-card">

          {chargement ? (

            <p className="chart-empty">Chargement...</p>

          ) : (

            <RapportTable lignes={lignes} mode="agrege" />

          )}

        </div>

      )}

    </div>

  );

}



export default Rapports;

