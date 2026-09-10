import "./DetailGlobalTable.css";

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur);
}

function cellulesMois(mois, prefix) {
  return mois?.flatMap((m) => [
    <td key={`${prefix}-${m.code}-ca`} className="num">{formaterMontant(m.caHt)}</td>,
    <td key={`${prefix}-${m.code}-comm`} className="num">{formaterMontant(m.commissionShop)}</td>,
    <td key={`${prefix}-${m.code}-reste`} className="num">{formaterMontant(m.reste)}</td>,
  ]) ?? [];
}

function DetailGlobalTable({
  lignes,
  moisColonnes,
  totaux,
  totauxPdv,
  totauxParMois,
  colonneTypeProduit,
  colonneProduit,
}) {
  if (!lignes || lignes.length === 0) {
    return <p className="chart-empty">Aucune donnée pour ces filtres</p>;
  }

  const mois = moisColonnes ?? [];

  return (
    <div className="detail-global-table-wrapper">
      <table className="detail-global-table">
        <thead>
          <tr>
            <th rowSpan={2}>Company ID</th>
            <th rowSpan={2}>Company Name</th>
            <th rowSpan={2}>Shop ID</th>
            <th rowSpan={2}>Shop Name</th>
            <th rowSpan={2}>Shop Type</th>
            <th rowSpan={2}>Shop Statut</th>
            <th rowSpan={2}>Responsable régional</th>
            {colonneTypeProduit && <th rowSpan={2}>Type de produit</th>}
            {colonneProduit && <th rowSpan={2}>Produit</th>}
            <th rowSpan={2}>Nbr Trx</th>
            <th rowSpan={2}>Flux</th>
            <th rowSpan={2}>CA HT</th>
            <th rowSpan={2}>CA TTC</th>
            {mois.map((code) => (
              <th key={code} colSpan={3} className="detail-global-mois-header">
                {code.replace("-", "/")}
              </th>
            ))}
            <th colSpan={3} className="detail-global-total-header">Total période</th>
          </tr>
          <tr>
            {mois.flatMap((code) => [
              <th key={`sub-${code}-ca`} className="detail-global-sub">CA HT</th>,
              <th key={`sub-${code}-comm`} className="detail-global-sub">Commission shop</th>,
              <th key={`sub-${code}-reste`} className="detail-global-sub">Reste</th>,
            ])}
            <th className="detail-global-sub">CA HT</th>
            <th className="detail-global-sub">Commission shop</th>
            <th className="detail-global-sub">Reste</th>
          </tr>
        </thead>
        <tbody>
          {lignes.map((ligne) => (
            <tr key={`${ligne.shopId}-${ligne.produit ?? ""}-${ligne.productType ?? ""}`}>
              <td>{ligne.companyId || "—"}</td>
              <td>{ligne.companyName || "—"}</td>
              <td>{ligne.shopId || "—"}</td>
              <td>{ligne.shopName || "—"}</td>
              <td>{ligne.shopType || "—"}</td>
              <td>{ligne.shopStatut || "—"}</td>
              <td>{ligne.regional || "—"}</td>
              {colonneTypeProduit && <td>{ligne.productType || "—"}</td>}
              {colonneProduit && <td>{ligne.produit || "—"}</td>}
              <td className="num">{formaterMontant(ligne.nbrTrx)}</td>
              <td className="num">{formaterMontant(ligne.flux)}</td>
              <td className="num">{formaterMontant(ligne.caHt)}</td>
              <td className="num">{formaterMontant(ligne.caTtc)}</td>
              {cellulesMois(ligne.mois, ligne.shopId)}
              <td className="num detail-global-total-cell">{formaterMontant(ligne.total?.caHt)}</td>
              <td className="num detail-global-total-cell">{formaterMontant(ligne.total?.commissionShop)}</td>
              <td className="num detail-global-total-cell">{formaterMontant(ligne.total?.reste)}</td>
            </tr>
          ))}
          {totaux && totauxPdv && (
            <tr className="detail-global-total-row">
              <td className="detail-global-total-label">TOTAL</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              {colonneTypeProduit && <td>—</td>}
              {colonneProduit && <td>—</td>}
              <td className="num">{formaterMontant(totauxPdv.nbrTrx)}</td>
              <td className="num">{formaterMontant(totauxPdv.flux)}</td>
              <td className="num">{formaterMontant(totauxPdv.caHt)}</td>
              <td className="num">{formaterMontant(totauxPdv.caTtc)}</td>
              {cellulesMois(totauxParMois, "tot")}
              <td className="num">{formaterMontant(totaux.caHt)}</td>
              <td className="num">{formaterMontant(totaux.commissionShop)}</td>
              <td className="num">{formaterMontant(totaux.reste)}</td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

export default DetailGlobalTable;
