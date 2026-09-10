import { createContext, useContext, useState } from "react";

const FiltresContext = createContext(null);

export function FiltresProvider({ children }) {
  // null = l'utilisateur n'a pas encore cliqué sur "Chercher" ;
  // un objet (même vide {}) = une recherche a été lancée avec ces filtres
  const [filtres, setFiltres] = useState(null);

  return (
    <FiltresContext.Provider value={{ filtres, setFiltres }}>
      {children}
    </FiltresContext.Provider>
  );
}

export function useFiltres() {
  return useContext(FiltresContext);
}