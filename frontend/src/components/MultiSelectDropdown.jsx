import { useEffect, useMemo, useRef, useState } from "react";
import { Search, X } from "lucide-react";
import { filtrerOptionsFuzzy } from "../utils/fuzzySearch";
import "./MultiSelectDropdown.css";

function MultiSelectDropdown({
  label,
  options,
  valeursChoisies = [],
  onChange,
  placeholder = "Rechercher...",
}) {
  const [ouvert, setOuvert] = useState(false);
  const [recherche, setRecherche] = useState("");
  const ref = useRef(null);
  const inputRef = useRef(null);
  const liste = options || [];
  const selection = valeursChoisies || [];

  const optionsFiltrees = useMemo(
    () => filtrerOptionsFuzzy(liste, recherche),
    [liste, recherche]
  );

  useEffect(() => {
    function fermer(e) {
      if (ref.current && !ref.current.contains(e.target)) {
        setOuvert(false);
        setRecherche("");
      }
    }
    document.addEventListener("mousedown", fermer);
    return () => document.removeEventListener("mousedown", fermer);
  }, []);

  useEffect(() => {
    if (ouvert) {
      setTimeout(() => inputRef.current?.focus(), 0);
    }
  }, [ouvert]);

  function basculer(valeur) {
    if (selection.includes(valeur)) {
      onChange(selection.filter((v) => v !== valeur));
    } else {
      onChange([...selection, valeur]);
    }
  }

  const libelle = selection.length === 0
    ? "Tous"
    : selection.length === 1
      ? selection[0]
      : `${selection.length} sélectionnés`;

  return (
    <div className="filter-group multi-select" ref={ref}>
      <label>{label}</label>
      <button
        type="button"
        className="multi-select-trigger"
        onClick={() => setOuvert(!ouvert)}
      >
        {libelle} <span>▾</span>
      </button>

      {ouvert && (
        <div className="multi-select-dropdown">
          <div className="multi-select-search">
            <Search size={13} className="multi-select-search-icon" />
            <input
              ref={inputRef}
              type="text"
              className="multi-select-search-input"
              placeholder={placeholder}
              value={recherche}
              onChange={(e) => setRecherche(e.target.value)}
            />
            {recherche && (
              <button
                type="button"
                className="multi-select-search-clear"
                onClick={() => setRecherche("")}
                aria-label="Effacer"
              >
                <X size={12} />
              </button>
            )}
          </div>

          <div className="multi-select-option multi-select-clear" onClick={() => onChange([])}>
            Tout désélectionner
          </div>

          {optionsFiltrees.length === 0 ? (
            <p className="multi-select-empty">Aucun résultat pour « {recherche} »</p>
          ) : (
            optionsFiltrees.map((opt) => (
              <label key={opt} className="multi-select-option">
                <input
                  type="checkbox"
                  checked={selection.includes(opt)}
                  onChange={() => basculer(opt)}
                />
                {opt}
              </label>
            ))
          )}
        </div>
      )}
    </div>
  );
}

export default MultiSelectDropdown;
