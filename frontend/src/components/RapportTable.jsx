import "./RapportTable.css";

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur);
}

function RapportTable({ lignes, mode }) {
  if (!lignes || lignes.length === 0) {
    return <p className="chart-empty">Aucune donnée pour ces filtres</p>;
  }

  return (
    <div className="rapport-table-wrapper">
      <table className="rapport-table">
        <thead>
          <tr>
            <th>{mode === "detail" ? "Date" : "Libellé"}</th>
            {mode === "detail" && (
              <>
                <th>Agence</th>
                <th>Ville</th>
                <th>Responsable régional</th>
                <th>Produit</th>
              </>
            )}
            <th>Transactions</th>
            <th>CA TTC</th>
            <th>CA HT</th>
            <th>Commission TTC</th>
            <th>Commission HT</th>
            <th>Reste TTC</th>
            <th>Reste HT</th>
          </tr>
        </thead>
        <tbody>
          {lignes.map((ligne, index) => (
            <tr key={index}>
              <td>{mode === "detail" ? ligne.dateJour : ligne.libelle}</td>
              {mode === "detail" && (
                <>
                  <td>{ligne.agenceNom}</td>
                  <td>{ligne.ville}</td>
                  <td>{ligne.region}</td>
                  <td>{ligne.produit}</td>
                </>
              )}
              <td className="num">{mode === "detail" ? "1" : formaterMontant(ligne.nbTransactions)}</td>
              <td className="num">{formaterMontant(ligne.caTtc)}</td>
              <td className="num">{formaterMontant(ligne.caHt)}</td>
              <td className="num">{formaterMontant(ligne.commissionTtc)}</td>
              <td className="num">{formaterMontant(ligne.commissionHt)}</td>
              <td className="num">{formaterMontant(ligne.resteTtc)}</td>
              <td className="num">{formaterMontant(ligne.resteHt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default RapportTable;
