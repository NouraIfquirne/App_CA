import "./DetailPdvTable.css";

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur);
}

function DetailPdvTable({ lignes, totaux, colonneTypeProduit, colonneProduit }) {
  if (!lignes || lignes.length === 0) {
    return <p className="chart-empty">Aucune donnée pour ces filtres</p>;
  }

  return (
    <div className="detail-pdv-table-wrapper">
      <table className="detail-pdv-table">
        <thead>
          <tr>
            <th>Company ID</th>
            <th>Company Name</th>
            <th>Shop ID</th>
            <th>Shop Name</th>
            <th>Shop Type</th>
            <th>Shop Statut</th>
            <th>Responsable régional</th>
            {colonneTypeProduit && <th>Type de produit</th>}
            {colonneProduit && <th>Produit</th>}
            <th>Nbr Trx</th>
            <th>Flux</th>
            <th>CA HT</th>
            <th>CA TTC</th>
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
            </tr>
          ))}
          {totaux && (
            <tr className="detail-pdv-total-row">
              <td className="detail-pdv-total-label">TOTAL</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              <td>—</td>
              {colonneTypeProduit && <td>—</td>}
              {colonneProduit && <td>—</td>}
              <td className="num">{formaterMontant(totaux.nbrTrx)}</td>
              <td className="num">{formaterMontant(totaux.flux)}</td>
              <td className="num">{formaterMontant(totaux.caHt)}</td>
              <td className="num">{formaterMontant(totaux.caTtc)}</td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

export default DetailPdvTable;
