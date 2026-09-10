import "./ClassementBarList.css";

function formaterMontant(valeur) {
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function ClassementBarList({ data, couleur }) {
  const liste = data || [];
  const maxCa = Math.max(...liste.map((item) => item.caTtc), 1);

  return (
    <div className="classement-bar-list">
      {liste.length === 0 ? (
        <p className="chart-empty">Aucune donnée pour cette période</p>
      ) : (
        liste.map((item, index) => (
          <div className="classement-bar-row" key={item.libelle}>
            <div className="classement-bar-header">
              <span className="classement-rank" style={{ background: couleur }}>{index + 1}</span>
              <span className="classement-label">{item.libelle}</span>
              <span className="classement-montant">{formaterMontant(item.caTtc)}</span>
              <span className="classement-pct">{item.partPourcentage?.toFixed(1)}%</span>
            </div>
            <div className="classement-bar-track">
              <div
                className="classement-bar-fill"
                style={{ width: `${(item.caTtc / maxCa) * 100}%`, background: couleur }}
              />
            </div>
          </div>
        ))
      )}
    </div>
  );
}

export default ClassementBarList;
