import "./TopAgences.css"; // réutilise le style de tableau déjà existant

const NOMS_MOIS = ["Jan", "Fév", "Mar", "Avr", "Mai", "Jun", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc"];

function formaterMontant(valeur) {
  return new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 0 }).format(valeur) + " MAD";
}

function EvolutionMensuelleTable({ data }) {
  const liste = data || [];

  return (
    <div className="chart-card">
      <p className="chart-title">Chiffre d'affaires par mois</p>
      {liste.length === 0 ? (
        <p className="chart-empty">Aucune donnée pour cette année</p>
      ) : (
        <table className="agences-table">
          <tbody>
            {liste.map((m) => (
              <tr key={m.mois}>
                <td>{NOMS_MOIS[m.mois - 1]}</td>
                <td className="ca-cell">{formaterMontant(m.caTtc)}</td>
                <td style={{ textAlign: "right", color: m.tauxEvolution == null ? "#9CA3AF" : m.tauxEvolution >= 0 ? "#16A34A" : "#DC2626", fontSize: "12px", width: "70px" }}>
                  {m.tauxEvolution == null ? "—" : `${m.tauxEvolution >= 0 ? "+" : ""}${m.tauxEvolution.toFixed(1)}%`}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default EvolutionMensuelleTable;