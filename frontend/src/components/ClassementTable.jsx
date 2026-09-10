import "./TopAgences.css";

function formaterMontant(valeur) {
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function ClassementTable({ titre, data }) {
  const liste = data || [];

  return (
    <div className="chart-card">
      <p className="chart-title">{titre}</p>
      {liste.length === 0 ? (
        <p className="chart-empty">Aucune donnée pour cette période</p>
      ) : (
        <table className="agences-table">
          <tbody>
            {liste.map((item, index) => (
              <tr key={item.libelle}>
                <td className="rank-cell">
                  <span className="rank-badge">{index + 1}</span>
                  {item.libelle}
                </td>
                <td className="ca-cell">{formaterMontant(item.caTtc)}</td>
                <td style={{ textAlign: "right", color: "#6B7280", fontSize: "12px", width: "60px" }}>
                  {item.partPourcentage?.toFixed(1)}%
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default ClassementTable;