import "./TopAgences.css";

function formaterMontant(valeur) {
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function TopAgences({ agences }) {
  const liste = agences || [];

  return (
    <div className="chart-card">
      <p className="chart-title">Top agences par chiffre d'affaires</p>
      {liste.length === 0 ? (
        <p className="chart-empty">Aucune donnée pour cette période</p>
      ) : (
        <table className="agences-table">
          <tbody>
            {liste.map((a, index) => (
              <tr key={a.libelle}>
                <td className="rank-cell">
                  <span className="rank-badge">{index + 1}</span>
                  {a.libelle}
                </td>
                <td className="ca-cell">{formaterMontant(a.caTtc)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default TopAgences;