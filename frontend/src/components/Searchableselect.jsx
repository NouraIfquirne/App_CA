import { useState, useRef, useEffect, useMemo } from "react";
import { ChevronDown, Search, X } from "lucide-react";
import { fuzzyScore } from "../utils/fuzzySearch";
import "./SearchableSelect.css";

function highlightMatch(text, query) {
  const str = String(text);

  if (!query.trim()) {
    return str;
  }

  const idx = str
    .toLowerCase()
    .indexOf(query.trim().toLowerCase());

  if (idx === -1) {
    return str;
  }

  return (
    <>
      {str.slice(0, idx)}

      <mark className="ssel-highlight">
        {str.slice(
          idx,
          idx + query.trim().length
        )}
      </mark>

      {str.slice(
        idx + query.trim().length
      )}
    </>
  );
}

export default function SearchableSelect({
  label,
  options = [],
  value,
  onChange,
  allLabel = "Tous",
  placeholder = "Rechercher...",
  avecListe = true,
}) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState("");
  const [activeIndex, setActiveIndex] = useState(0);

  // Texte saisi dans le champ
  const [texte, setTexte] = useState(
    value || ""
  );

  const containerRef = useRef(null);
  const inputRef = useRef(null);

  /*
   * Synchronise le champ avec la valeur venant
   * du composant parent.
   */
  useEffect(() => {
    setTexte(value || "");
  }, [value]);

  /*
   * Libellé de la valeur sélectionnée
   * pour les champs avec liste.
   */
  const selectedLabel =
    value === "" || value == null
      ? allLabel
      : String(value);

  /*
   * Recherche floue
   * Utilisée uniquement lorsque la liste est activée.
   */
  const filtered = useMemo(() => {
    if (!query.trim()) {
      return options;
    }

    return options
      .map((item) => ({
        item,
        score: fuzzyScore(query, item),
      }))
      .filter((r) => r.score >= 0)
      .sort((a, b) => b.score - a.score)
      .map((r) => r.item);
  }, [query, options]);

  const results = query.trim()
    ? filtered
    : [allLabel, ...options];

  /*
   * Remet l'index actif à zéro
   * lorsqu'on change la recherche.
   */
  useEffect(() => {
    setActiveIndex(0);
  }, [query, open]);

  /*
   * Fermer le composant lorsqu'on clique
   * en dehors.
   */
  useEffect(() => {
    function handleClickOutside(e) {
      if (
        containerRef.current &&
        !containerRef.current.contains(e.target)
      ) {
        setOpen(false);
        setQuery("");
      }
    }

    document.addEventListener(
      "mousedown",
      handleClickOutside
    );

    return () => {
      document.removeEventListener(
        "mousedown",
        handleClickOutside
      );
    };
  }, []);

  /*
   * Sélection d'une option dans la liste.
   */
  function selectItem(item) {
    const nouvelleValeur =
      item === allLabel ? "" : item;

    setTexte(nouvelleValeur);

    onChange(nouvelleValeur);

    setOpen(false);
    setQuery("");
  }

  /*
   * Saisie libre.
   *
   * Pour avecListe=false :
   * l'utilisateur peut taper directement un ID.
   *
   * Pour avecListe=true :
   * le comportement de recherche normal
   * est conservé.
   */
  function saisir(nouveauTexte) {
    setTexte(nouveauTexte);

    if (avecListe) {
      setQuery(nouveauTexte);
      setOpen(true);
    }

    /*
     * Important :
     * la valeur tapée est directement envoyée
     * au composant parent.
     */
    onChange(nouveauTexte.trim());
  }

  /*
   * Effacer le champ.
   */
  function effacer() {
    setTexte("");
    setQuery("");
    onChange("");
    setOpen(false);
  }

  /*
   * Gestion clavier pour les listes.
   */
  function handleKeyDown(e) {
    if (e.key === "ArrowDown") {
      e.preventDefault();

      setActiveIndex((i) =>
        Math.min(
          i + 1,
          results.length - 1
        )
      );
    }

    else if (e.key === "ArrowUp") {
      e.preventDefault();

      setActiveIndex((i) =>
        Math.max(i - 1, 0)
      );
    }

    else if (e.key === "Enter") {
      e.preventDefault();

      if (
        results[activeIndex] !== undefined
      ) {
        selectItem(
          results[activeIndex]
        );
      }
    }

    else if (e.key === "Escape") {
      setOpen(false);
      setQuery("");
    }
  }

  /*
   * Vérification de l'existence de l'ID.
   *
   * Cette vérification est utilisée uniquement
   * lorsque la liste est désactivée.
   */
  const idIntrouvable =
    !avecListe &&
    texte.trim() !== "" &&
    options.length > 0 &&
    !options
      .map((item) => String(item).trim())
      .includes(texte.trim());

  return (
    <div
      className="ssel-wrap"
      ref={containerRef}
    >
      {label && (
        <label>{label}</label>
      )}

      <div className="ssel-control">

        {/* =========================================
            MODE SANS LISTE
            Exemple : ID Société
        ========================================= */}
        {!avecListe ? (
          <div className="ssel-input-row">

            <input
              ref={inputRef}
              type="text"
              className="ssel-input"
              placeholder={placeholder}
              value={texte}
              onChange={(e) =>
                saisir(e.target.value)
              }
            />

            {texte && (
              <button
                type="button"
                className="ssel-clear"
                onClick={effacer}
                aria-label="Effacer"
              >
                <X size={12} />
              </button>
            )}

          </div>

        ) : !open ? (

          /* =========================================
             MODE NORMAL : bouton + liste
          ========================================= */
          <button
            type="button"
            className="ssel-trigger"
            onClick={() => {
              setOpen(true);

              setTimeout(() => {
                inputRef.current?.focus();
              }, 0);
            }}
          >
            <span>
              {selectedLabel}
            </span>

            <ChevronDown
              size={14}
              className="ssel-chevron"
            />
          </button>

        ) : (

          /* =========================================
             MODE RECHERCHE NORMAL
          ========================================= */
          <div className="ssel-input-row">

            <Search
              size={13}
              className="ssel-search-icon"
            />

            <input
              ref={inputRef}
              type="text"
              className="ssel-input"
              placeholder={placeholder}
              value={query}
              onChange={(e) =>
                setQuery(e.target.value)
              }
              onKeyDown={handleKeyDown}
            />

            {query && (
              <button
                type="button"
                className="ssel-clear"
                onClick={() =>
                  setQuery("")
                }
                aria-label="Effacer"
              >
                <X size={12} />
              </button>
            )}

          </div>
        )}

        {avecListe && open && (
          <ul
            className="ssel-list"
            role="listbox"
          >
            {results.length === 0 ? (

              <li className="ssel-empty">
                Aucun résultat pour «{" "}
                {query} »
              </li>

            ) : (

              results.map((item, i) => (

                <li
                  key={item}
                  role="option"
                  aria-selected={
                    item === selectedLabel
                  }
                  className={
                    "ssel-option" +
                    (
                      i === activeIndex
                        ? " ssel-option-active"
                        : ""
                    ) +
                    (
                      item === selectedLabel
                        ? " ssel-option-selected"
                        : ""
                    )
                  }
                  onMouseEnter={() =>
                    setActiveIndex(i)
                  }
                  onMouseDown={(e) => {
                    e.preventDefault();
                    selectItem(item);
                  }}
                >
                  {item === allLabel
                    ? item
                    : highlightMatch(
                        item,
                        query
                      )}
                </li>

              ))
            )}
          </ul>
        )}

      </div>


      {!avecListe &&
        idIntrouvable && (
          <p className="searchable-select-warning">
            Cet id n'existe pas
          </p>
        )}

    </div>
  );
}


