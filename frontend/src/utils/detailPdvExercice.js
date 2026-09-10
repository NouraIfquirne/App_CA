const ANNEE_COURANTE = new Date().getFullYear();

function aujourdhuiISO() {
  return new Date().toISOString().slice(0, 10);
}

export function exerciceCourant() {
  const annee = ANNEE_COURANTE;
  const aujourdhui = aujourdhuiISO();
  return {
    exercice: "A",
    anneeExercice: annee,
    titre: "Détail par PDV A (en cours)",
    sousTitre: `Synthèse par point de vente (PDV/POS) — ${annee}`,
    dateMin: `${annee}-01-01`,
    dateMax: aujourdhui,
    periodeDefaut: () => ({
      dateDebut: `${annee}-01-01`,
      dateFin: aujourdhui,
    }),
    prefixeExport: "detail_pdv_a",
  };
}

export function exercicePrecedent() {
  const annee = ANNEE_COURANTE - 1;
  return {
    exercice: "A_M1",
    anneeExercice: annee,
    titre: "Détail par PDV A-1",
    sousTitre: `Synthèse par point de vente (PDV/POS) — ${annee}`,
    dateMin: `${annee}-01-01`,
    dateMax: `${annee}-12-31`,
    periodeDefaut: () => ({
      dateDebut: `${annee}-01-01`,
      dateFin: `${annee}-12-31`,
    }),
    prefixeExport: "detail_pdv_a_m1",
  };
}
