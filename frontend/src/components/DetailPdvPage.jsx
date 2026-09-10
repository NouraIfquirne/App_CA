import { useEffect, useState } from "react";
import apiClient from "../services/apiClient";
import MultiSelectDropdown from "./MultiSelectDropdown";
import "../pages/Dashboard.css";
import "../pages/Detail.css";
import DetailPdvTable from "./DetailPdvTable";
import DetailGlobalTable from "./DetailGlobalTable";

const TAILLE_PAGE = 50;

function buildParams(filtres, page, exercice) {
  const params = {
    dateDebut: filtres.dateDebut,
    dateFin: filtres.dateFin,
    exercice,
    page,
    taillePage: TAILLE_PAGE,
  };

  if (filtres.companyIds?.length > 0) params.companyIds = filtres.companyIds;
  if (filtres.shopIds?.length > 0) params.shopIds = filtres.shopIds;
  if (filtres.companyNames?.length > 0) params.companyNames = filtres.companyNames;
  if (filtres.shopNames?.length > 0) params.shopNames = filtres.shopNames;
  if (filtres.produits?.length > 0) params.produits = filtres.produits;
  if (filtres.productTypes?.length > 0) params.productTypes = filtres.productTypes;
  if (filtres.flags?.length > 0) params.flags = filtres.flags;
  if (filtres.datesTrs?.length > 0) params.datesTrs = filtres.datesTrs;

  return params;
}

function fusionnerListes(a = [], b = []) {
  return [...new Set([...a, ...b].filter(Boolean))].sort((x, y) =>
    String(x).localeCompare(String(y), "fr", { sensitivity: "base" })
  );
}

function messageErreurApi(err, defaut, contexte = "recherche") {
  if (!err.response) {
    if (err.code === "ECONNABORTED") {
      if (contexte === "filtres") {
        return "Le chargement des filtres a pris trop de temps. Réessayez dans quelques instants.";
      }
      if (contexte === "rapport-global") {
        return "Le rapport global a pris trop de temps. Réduisez la période ou ajoutez des filtres (shop, société…).";
      }
      return "La recherche a pris trop de temps. Réduisez la période ou simplifiez les filtres.";
    }
    return "Connexion refusée : le serveur backend (http://localhost:8080) ne répond pas. Lancez-le avec mvn spring-boot:run dans le dossier backend.";
  }
  return err.response?.data?.message || defaut;
}

function filtresInitiaux(config) {
  const periode = config.periodeDefaut();
  return {
    dateDebut: periode.dateDebut,
    dateFin: periode.dateFin,
    companyIds: [],
    shopIds: [],
    shopNames: [],
    companyNames: [],
    produits: [],
    productTypes: [],
    flags: [],
    datesTrs: [],
  };
}

function DetailPdvPage({ config }) {
  const { exercice, anneeExercice, titre, sousTitre, dateMin, dateMax, prefixeExport } = config;

  const [filtres, setFiltres] = useState(() => filtresInitiaux(config));
  const [options, setOptions] = useState({
    companyIds: [],
    shopIds: [],
    companyNames: [],
    shopNames: [],
    produits: [],
    productTypes: [],
    flags: [],
    datesTrs: [],
  });
  const [resultat, setResultat] = useState(null);
  const [resultatGlobal, setResultatGlobal] = useState(null);
  const [modeAffichage, setModeAffichage] = useState("detail");
  const [page, setPage] = useState(0);
  const [chargement, setChargement] = useState(false);
  const [exportEnCours, setExportEnCours] = useState(false);
  const [erreur, setErreur] = useState(null);
  const [erreurFiltres, setErreurFiltres] = useState(null);
  const [rechercheActive, setRechercheActive] = useState(false);
  const [tousLesProduits, setTousLesProduits] = useState([]);
  const [chargementFiltres, setChargementFiltres] = useState(true);

  useEffect(() => {
    let annule = false;
    setChargementFiltres(true);
    setErreurFiltres(null);

    apiClient
      .get("/dashboard/filtres-detail", {
        params: { exercice },
        timeout: 180000,
      })
      .then((detailRes) => {
        if (annule) return;
        const d = detailRes.data ?? {};
        setTousLesProduits(d.produits ?? []);
        setOptions({
          companyIds: d.companyIds ?? [],
          shopIds: d.shopIds ?? [],
          companyNames: d.companyNames ?? [],
          shopNames: d.shopNames ?? [],
          produits: d.produits ?? [],
          productTypes: d.productTypes ?? [],
          flags: d.flags ?? [],
          datesTrs: d.datesTrs ?? [],
        });
        setChargementFiltres(false);
      })
      .catch((err) => {
        if (annule) return;
        setChargementFiltres(false);
        setErreurFiltres(
          messageErreurApi(
            err,
            "Impossible de charger les listes de filtres. Vérifiez que le backend est démarré.",
            "filtres"
          )
        );
      });

    return () => { annule = true; };
  }, [exercice]);

  useEffect(() => {
    if (filtres.productTypes.length === 0) {
      setOptions((prev) => ({ ...prev, produits: tousLesProduits }));
      return;
    }

    Promise.all(
      filtres.productTypes.map((type) =>
        apiClient.get("/dashboard/filtres", { params: { productType: type } })
      )
    )
      .then((responses) => {
        const produitsFiltres = fusionnerListes(
          ...responses.map((r) => r.data?.produits ?? [])
        );
        setOptions((prev) => ({ ...prev, produits: produitsFiltres }));
        setFiltres((prev) => ({
          ...prev,
          produits: prev.produits.filter((p) => produitsFiltres.includes(p)),
        }));
      })
      .catch((err) => {
        console.error("Erreur chargement produits filtrés:", err);
      });
  }, [filtres.productTypes, tousLesProduits]);

  function modifierFiltre(champ, valeur) {
    setFiltres((prev) => {
      const next = { ...prev, [champ]: valeur };
      if (champ === "productTypes") {
        next.produits = [];
      }
      return next;
    });
    setErreur(null);
  }

  function validerPeriode() {
    if (!filtres.dateDebut || !filtres.dateFin) {
      return "Renseignez les dates Du et Au.";
    }
    if (filtres.dateDebut > filtres.dateFin) {
      return "La date de début doit être antérieure ou égale à la fin.";
    }
    if (filtres.dateDebut < dateMin || filtres.dateFin > dateMax) {
      return `Les dates doivent rester dans l'exercice ${anneeExercice} (${dateMin} au ${dateMax}).`;
    }
    return null;
  }

  function chercher() {
    const erreurPeriode = validerPeriode();
    if (erreurPeriode) {
      setErreur(erreurPeriode);
      return;
    }
    setPage(0);
    setRechercheActive(true);
    setModeAffichage("detail");
    setResultatGlobal(null);
    charger(0);
  }

  function chargerGlobal(pageCible) {
    const erreurPeriode = validerPeriode();
    if (erreurPeriode) {
      setErreur(erreurPeriode);
      return;
    }

    setChargement(true);
    setErreur(null);

    apiClient
      .get("/dashboard/detail-pdv/rapport-global", {
        params: buildParams(filtres, pageCible, exercice),
        paramsSerializer: { indexes: null },
        timeout: 180000,
      })
      .then((res) => {
        setResultatGlobal(res.data);
        setPage(pageCible);
        setModeAffichage("global");
        setChargement(false);
      })
      .catch((err) => {
        setErreur(
          messageErreurApi(
            err,
            "Erreur lors du chargement du rapport global.",
            "rapport-global"
          )
        );
        setChargement(false);
      });
  }

  function afficherDetail(pageCible = page) {
    setModeAffichage("detail");
    if (!resultat) {
      charger(pageCible);
    }
  }

  function charger(pageCible) {
    const erreurPeriode = validerPeriode();
    if (erreurPeriode) {
      setErreur(erreurPeriode);
      return;
    }

    setChargement(true);
    setErreur(null);

    apiClient
      .get("/dashboard/detail-pdv", {
        params: buildParams(filtres, pageCible, exercice),
        paramsSerializer: { indexes: null },
      })
      .then((res) => {
        setResultat(res.data);
        setPage(pageCible);
        setChargement(false);
      })
      .catch((err) => {
        setErreur(messageErreurApi(err, "Erreur lors du chargement."));
        setChargement(false);
      });
  }

  function reinitialiser() {
    setFiltres(filtresInitiaux(config));
    setResultat(null);
    setResultatGlobal(null);
    setModeAffichage("detail");
    setPage(0);
    setErreur(null);
    setRechercheActive(false);
  }

  async function exporter(format) {
    const erreurPeriode = validerPeriode();
    if (erreurPeriode) {
      setErreur(erreurPeriode);
      return;
    }

    setExportEnCours(true);
    try {
      const params = buildParams(filtres, 0, exercice);
      delete params.page;
      delete params.taillePage;

      const isGlobal = modeAffichage === "global";
      const url = isGlobal
        ? `/dashboard/detail-pdv/rapport-global/export-${format}`
        : `/dashboard/detail-pdv/export-${format}`;
      const nomFichier = isGlobal ? `${prefixeExport}_global` : prefixeExport;

      const reponse = await apiClient.get(url, {
        params,
        paramsSerializer: { indexes: null },
        responseType: "blob",
      });

      const blobUrl = window.URL.createObjectURL(new Blob([reponse.data]));
      const lien = document.createElement("a");
      lien.href = blobUrl;
      lien.download = `${nomFichier}.${format === "excel" ? "xlsx" : "csv"}`;
      document.body.appendChild(lien);
      lien.click();
      lien.remove();
      window.URL.revokeObjectURL(blobUrl);
    } finally {
      setExportEnCours(false);
    }
  }

  const totalPages = (modeAffichage === "global" ? resultatGlobal : resultat)
    ? Math.ceil((modeAffichage === "global" ? resultatGlobal.totalLignes : resultat.totalLignes) / TAILLE_PAGE)
    : 0;

  function changerPage(pageCible) {
    if (modeAffichage === "global") {
      chargerGlobal(pageCible);
    } else {
      charger(pageCible);
    }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>{titre}</h1>
          <p className="page-subtitle">{sousTitre}</p>
        </div>
      </div>

      <div className={`detail-filter-panel${chargementFiltres ? " detail-filter-panel--loading" : ""}`}>
        {chargementFiltres && (
          <p className="detail-filter-loading">Chargement des listes de filtres...</p>
        )}
        <div className="detail-filter-dates">
          <div className="filter-group">
            <label>Du</label>
            <input
              type="date"
              className="filter-date-input"
              value={filtres.dateDebut}
              min={dateMin}
              max={dateMax}
              onChange={(e) => modifierFiltre("dateDebut", e.target.value)}
            />
          </div>
          <div className="filter-group">
            <label>Au</label>
            <input
              type="date"
              className="filter-date-input"
              value={filtres.dateFin}
              min={dateMin}
              max={dateMax}
              onChange={(e) => modifierFiltre("dateFin", e.target.value)}
            />
          </div>
        </div>

        <div className="detail-filter-group">
          <span className="detail-filter-tag">PDV / POS</span>
          <div className="detail-filter-pair">
            <MultiSelectDropdown
              label="Shop ID"
              options={options.shopIds}
              valeursChoisies={filtres.shopIds}
              onChange={(v) => modifierFiltre("shopIds", v)}
              placeholder="Rechercher ID..."
            />
            <MultiSelectDropdown
              label="Shop Name"
              options={options.shopNames}
              valeursChoisies={filtres.shopNames}
              onChange={(v) => modifierFiltre("shopNames", v)}
              placeholder="Rechercher nom..."
            />
          </div>
          <div className="detail-filter-pair">
            <MultiSelectDropdown
              label="Company ID"
              options={options.companyIds}
              valeursChoisies={filtres.companyIds}
              onChange={(v) => modifierFiltre("companyIds", v)}
              placeholder="Rechercher ID..."
            />
            <MultiSelectDropdown
              label="Company Name"
              options={options.companyNames}
              valeursChoisies={filtres.companyNames}
              onChange={(v) => modifierFiltre("companyNames", v)}
              placeholder="Rechercher nom..."
            />
          </div>
          <div className="detail-filter-pair">
            <MultiSelectDropdown
              label="PRIVATE_DATA_1: Flag"
              options={options.flags}
              valeursChoisies={filtres.flags}
              onChange={(v) => modifierFiltre("flags", v)}
              placeholder="FR-M, Siege, Box..."
            />
            <MultiSelectDropdown
              label="PRIVATE_DATA_4 : date trs"
              options={options.datesTrs}
              valeursChoisies={filtres.datesTrs}
              onChange={(v) => modifierFiltre("datesTrs", v)}
              placeholder="CA_01-2026..."
            />
          </div>
        </div>

        <div className="detail-filter-group">
          <span className="detail-filter-tag">Services</span>
          <div className="detail-filter-pair">
            <MultiSelectDropdown
              label="Type de produit"
              options={options.productTypes}
              valeursChoisies={filtres.productTypes}
              onChange={(v) => modifierFiltre("productTypes", v)}
              placeholder="National / International..."
            />
            <MultiSelectDropdown
              label="Produit"
              options={options.produits}
              valeursChoisies={filtres.produits}
              onChange={(v) => modifierFiltre("produits", v)}
              placeholder="Rechercher..."
            />
          </div>
        </div>

        <div className="detail-filter-actions">
          <button className="filter-btn" onClick={chercher} disabled={chargement || chargementFiltres}>Chercher</button>
          <button className="filter-btn filter-btn-reset" onClick={reinitialiser} disabled={chargement || chargementFiltres}>Réinitialiser</button>
          {rechercheActive && (
            <div className="detail-export-btns">
              <button disabled={exportEnCours} onClick={() => exporter("csv")}>
                CSV{modeAffichage === "global" ? " Global" : ""}
              </button>
              <button disabled={exportEnCours} onClick={() => exporter("excel")}>
                Excel{modeAffichage === "global" ? " Global" : ""}
              </button>
            </div>
          )}
        </div>

        {erreurFiltres && <p className="filter-erreur-periode">{erreurFiltres}</p>}
        {erreur && <p className="filter-erreur-periode">{erreur}</p>}
      </div>

      {!rechercheActive ? (
        <p className="page-subtitle">
          Sélectionnez une période dans l'exercice {anneeExercice}, puis cliquez sur <strong>Chercher</strong>.
        </p>
      ) : chargement ? (
        <p className="page-subtitle">Chargement...</p>
      ) : (
        <div className="chart-card">
          {rechercheActive && (
            <div className="detail-mode-tabs">
              <button
                type="button"
                className={`detail-mode-tab${modeAffichage === "detail" ? " active" : ""}`}
                onClick={() => afficherDetail()}
              >
                Tableau détail
              </button>
              <button
                type="button"
                className={`detail-mode-tab${modeAffichage === "global" ? " active" : ""}`}
                onClick={() => chargerGlobal(page)}
                disabled={chargement}
              >
                Rapport Global
              </button>
            </div>
          )}
          <p className="chart-title">
            {(modeAffichage === "global" ? resultatGlobal?.totalLignes : resultat?.totalLignes) ?? 0} point(s) de vente — {filtres.dateDebut} au {filtres.dateFin}
            {modeAffichage === "global" && " — Rapport Global"}
          </p>
          {modeAffichage === "global" ? (
            <DetailGlobalTable
              lignes={resultatGlobal?.lignes}
              moisColonnes={resultatGlobal?.moisColonnes}
              totaux={resultatGlobal?.totaux}
              totauxPdv={resultatGlobal?.totauxPdv}
              totauxParMois={resultatGlobal?.totauxParMois}
              colonneTypeProduit={resultatGlobal?.colonneTypeProduit}
              colonneProduit={resultatGlobal?.colonneProduit}
            />
          ) : (
            <DetailPdvTable
              lignes={resultat?.lignes}
              totaux={resultat?.totaux}
              colonneTypeProduit={resultat?.colonneTypeProduit}
              colonneProduit={resultat?.colonneProduit}
            />
          )}

          {totalPages > 1 && (
            <div className="detail-pagination">
              <button disabled={page === 0} onClick={() => changerPage(page - 1)}>Précédent</button>
              <span>Page {page + 1} / {totalPages}</span>
              <button disabled={page >= totalPages - 1} onClick={() => changerPage(page + 1)}>Suivant</button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

export default DetailPdvPage;
