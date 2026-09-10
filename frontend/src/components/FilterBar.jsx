import { useEffect, useState } from "react";
import apiClient from "../services/apiClient";
import SearchableSelect from "./SearchableSelect";
import { useCache } from "../context/CacheContext";
import "./FilterBar.css";
import { useFiltres } from "../context/FiltresContext";


function FilterBar({ onChange, avecModePeriode = false, avantActions = null }) {
  const { filtres } = useFiltres();
  const { clearCache } = useCache();
  const [brouillon, setBrouillon] = useState(
    filtres || (avecModePeriode ? { modePeriode: "mois" } : {})
  );
  const [erreurPeriode, setErreurPeriode] = useState(null);
  const [options, setOptions] = useState({
    annees: [], regions: [], typesAgence: [], produits: [], societes: [],
    productTypes: [], societeIds: [],
  });

  const modePlage = avecModePeriode && brouillon.modePeriode === "plage";

  useEffect(() => {
    if (filtres) {
      setBrouillon(filtres);
    }
  }, [filtres]);

  useEffect(() => {
    apiClient
      .get("/dashboard/filtres", {
        params: {
          productType: brouillon.productType,
        },
      })
      .then((reponse) => setOptions(reponse.data))
      .catch((err) => console.error(err));
  }, [brouillon.productType]);

  function modifierBrouillon(champ, valeur) {
    const nouveau = {
      ...brouillon,
      [champ]: valeur || undefined,
    };

    // Si on change National/International,
    // on réinitialise le produit
    if (champ === "productType") {
      nouveau.produit = undefined;
    }

    if (champ === "modePeriode") {
      if (valeur === "mois") {
        nouveau.dateDebut = undefined;
        nouveau.dateFin = undefined;
      } else {
        nouveau.annee = undefined;
        nouveau.mois = undefined;
      }
    }

    setBrouillon(nouveau);
    setErreurPeriode(null);
  }

  function validerPeriode(b) {
    if (!avecModePeriode || b.modePeriode !== "plage") return null;
    if (!b.dateDebut || !b.dateFin) {
      return "Renseignez les dates Du et Au.";
    }
    if (b.dateDebut > b.dateFin) {
      return "La date de début doit être antérieure ou égale à la fin.";
    }
    return null;
  }

  function preparerFiltresPourEnvoi(b) {
    const payload = { ...b };
    if (avecModePeriode) {
      if (payload.modePeriode === "plage") {
        delete payload.annee;
        delete payload.mois;
      } else {
        delete payload.dateDebut;
        delete payload.dateFin;
      }
    } else {
      delete payload.modePeriode;
      delete payload.dateDebut;
      delete payload.dateFin;
    }
    return payload;
  }

  function chercher() {
    const erreur = validerPeriode(brouillon);
    if (erreur) {
      setErreurPeriode(erreur);
      return;
    }
    onChange(preparerFiltresPourEnvoi(brouillon));
  }

  function reinitialiser() {
    setBrouillon(avecModePeriode ? { modePeriode: "mois" } : {});
    setErreurPeriode(null);
    clearCache();
    onChange(null);
  }

  const mois = Array.from({ length: 12 }, (_, i) => i + 1);

  return (
    <div className="filter-bar">

      {avecModePeriode && (
        <div className="filter-group filter-mode-periode">
          <label>Période</label>
          <div className="filter-mode-periode-toggle">
            <button
              type="button"
              className={!modePlage ? "actif" : ""}
              onClick={() => modifierBrouillon("modePeriode", "mois")}
            >
              Par mois
            </button>
            <button
              type="button"
              className={modePlage ? "actif" : ""}
              onClick={() => modifierBrouillon("modePeriode", "plage")}
            >
              Par période
            </button>
          </div>
        </div>
      )}

      {avecModePeriode && modePlage ? (
        <>
          <div className="filter-group">
            <label>Du</label>
            <input
              type="date"
              className="filter-date-input"
              value={brouillon.dateDebut || ""}
              onChange={(e) => modifierBrouillon("dateDebut", e.target.value)}
            />
          </div>
          <div className="filter-group">
            <label>Au</label>
            <input
              type="date"
              className="filter-date-input"
              value={brouillon.dateFin || ""}
              onChange={(e) => modifierBrouillon("dateFin", e.target.value)}
            />
          </div>
        </>
      ) : (
        <>
          <SearchableSelect
            label="Année"
            options={options.annees}
            value={brouillon.annee || ""}
            onChange={(v) => modifierBrouillon("annee", v)}
            allLabel="Toutes"
            placeholder="Rechercher une année..."
          />

          <SearchableSelect
            label="Mois"
            options={mois}
            value={brouillon.mois || ""}
            onChange={(v) => modifierBrouillon("mois", v)}
            allLabel="Tous"
            placeholder="Rechercher un mois..."
          />
        </>
      )}

      <SearchableSelect
        label="Responsable régional"
        options={options.regions}
        value={brouillon.region || ""}
        onChange={(v) => modifierBrouillon("region", v)}
        allLabel="Tous"
        placeholder="Rechercher un responsable..."
      />

      <SearchableSelect
        label="Type d'agence"
        options={options.typesAgence}
        value={brouillon.typeAgence || ""}
        onChange={(v) => modifierBrouillon("typeAgence", v)}
        allLabel="Tous"
        placeholder="Rechercher un type..."
      />

    <div className="filter-group">
      <label>Type de produit</label>
      <select value={brouillon.productType || ""} onChange={(e) => modifierBrouillon("productType", e.target.value)}>
        <option value="">Tous</option>
        {options.productTypes.map((pt) => (
          <option key={pt} value={pt}>{pt}</option>
        ))}
      </select>
    </div>

      <SearchableSelect
        label="Produit"
        options={options.produits}
        value={brouillon.produit || ""}
        onChange={(v) => modifierBrouillon("produit", v)}
        allLabel="Tous"
        placeholder="Rechercher un produit..."
      />

      <SearchableSelect
        label="Société"
        options={options.societes}
        value={brouillon.societe || ""}
        onChange={(v) => modifierBrouillon("societe", v)}
        allLabel="Toutes"
        placeholder="Rechercher une société..."
      />

    <SearchableSelect
      label="ID Société"
      options={options.societeIds}
      value={brouillon.societeId || ""}
      onChange={(v) => modifierBrouillon("societeId", v)}
      allLabel="Toutes"
      placeholder="Saisir un ID de société..."
      avecListe={false}
    />
  

      {avantActions}

      <button
        className="filter-btn"
        onClick={chercher}
      >
        Chercher
      </button>

      <button
        className="filter-btn filter-btn-reset"
        onClick={reinitialiser}
      >
        Réinitialiser
      </button>

      {erreurPeriode && (
        <p className="filter-erreur-periode">{erreurPeriode}</p>
      )}

    </div>
  );
}

export default FilterBar;