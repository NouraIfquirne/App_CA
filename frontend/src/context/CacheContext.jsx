import { createContext, useContext, useRef } from "react";

const CacheContext = createContext(null);

export function CacheProvider({ children }) {
  const cache = useRef({});

  function getCache(cle) {
    return cache.current[cle];
  }

  function setCache(cle, valeur) {
    cache.current[cle] = valeur;
  }

  function clearCache() {
    cache.current = {};
  }

  return (
    <CacheContext.Provider value={{ getCache, setCache, clearCache }}>
      {children}
    </CacheContext.Provider>
  );
}

export function useCache() {
  return useContext(CacheContext);
}