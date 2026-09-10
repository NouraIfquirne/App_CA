import "./ReseauDetailTable.css";

function formaterMontant(valeur) {
  if (valeur === undefined || valeur === null) return "—";
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function ReseauDetailTable({ data, couleur = "#211E5E" }) {
  const liste = data || [];

  if (liste.length === 0) {
    return null;
  }

  const totalCa = liste.reduce((s, i) => s + Number(i.caTtc ?? 0), 0);
  const totalTrx = liste.reduce((s, i) => s + Number(i.nbTransactions ?? 0), 0);

  return (
    <div className="reseau-detail-table-wrap">
      <p className="reseau-chart-subtitle">Tableau détaillé</p>
      <div className="reseau-detail-table-scroll">
        <table className="reseau-detail-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Libellé</th>
              <th>CA TTC</th>
              <th>Part CA</th>
              <th>Nbr transactions</th>
            </tr>
          </thead>
          <tbody>
            {liste.map((item, index) => (
              <tr key={`${item.libelle}-${index}`}>
                <td>
                  <span className="reseau-detail-rank" style={{ background: couleur }}>
                    {index + 1}
                  </span>
                </td>
                <td>{item.libelle || "—"}</td>
                <td className="num">{formaterMontant(item.caTtc)}</td>
                <td className="num">{item.partPourcentage?.toFixed(1) ?? "—"} %</td>
                <td className="num">{item.nbTransactions ?? "—"}</td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <td colSpan={2} className="reseau-detail-total-label">TOTAL affiché</td>
              <td className="num">{formaterMontant(totalCa)}</td>
              <td className="num">100 %</td>
              <td className="num">{totalTrx}</td>
            </tr>
          </tfoot>
        </table>
      </div>
    </div>
  );
}

export default ReseauDetailTable;
