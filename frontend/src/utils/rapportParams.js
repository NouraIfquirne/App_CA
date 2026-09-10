/**
 * Construit les paramètres API pour les rapports agrégés.
 */
export function buildRapportParams(filtres) {
  if (!filtres) return null;

  const base = {
    region: filtres.region,
    typeAgence: filtres.typeAgence,
    produit: filtres.produit,
    productType: filtres.productType,
    societe: filtres.societe,
    societeId: filtres.societeId,
    agence: filtres.agence,
    cumule: filtres.cumule || undefined,
  };

  if (filtres.modePeriode === "plage") {
    return {
      ...base,
      dateDebut: filtres.dateDebut,
      dateFin: filtres.dateFin,
    };
  }

  return {
    ...base,
    annee: filtres.annee,
    mois: filtres.mois,
  };
}

/**
 * Construit les paramètres pour les répartitions (Analyse du Réseau).
 */
export function buildRepartitionParams(filtres, limit = 20) {
  if (!filtres) return null;

  return {
    annee: filtres.annee,
    mois: filtres.mois,
    cumule: filtres.cumule || undefined,
    region: filtres.region,
    typeAgence: filtres.typeAgence,
    produit: filtres.produit,
    productType: filtres.productType,
    societe: filtres.societe,
    societeId: filtres.societeId,
    limit,
  };
}

/**
 * Paramètres communs pour l'évolution journalière (filtres barre + période).
 */
export function buildEvolutionParams(filtres) {
  if (!filtres?.annee || !filtres?.mois) return null;

  return {
    annee: filtres.annee,
    mois: filtres.mois,
    produit: filtres.produit,
    productType: filtres.productType,
    societe: filtres.societe,
    societeId: filtres.societeId,
  };
}
