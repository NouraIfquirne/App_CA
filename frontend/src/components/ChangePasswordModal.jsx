import { useState } from "react";
import { changePassword } from "../services/authService";
import "./ChangePasswordModal.css";

function ChangePasswordModal({ onClose }) {
  const [ancienMotDePasse, setAncienMotDePasse] = useState("");
  const [nouveauMotDePasse, setNouveauMotDePasse] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const [erreur, setErreur] = useState("");
  const [succes, setSucces] = useState("");
  const [chargement, setChargement] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setErreur("");
    setSucces("");

    if (nouveauMotDePasse.length < 8) {
      setErreur("Le nouveau mot de passe doit contenir au moins 8 caractères.");
      return;
    }

    if (nouveauMotDePasse !== confirmation) {
      setErreur("La confirmation ne correspond pas au nouveau mot de passe.");
      return;
    }

    setChargement(true);
    try {
      const data = await changePassword(ancienMotDePasse, nouveauMotDePasse);
      setSucces(data.message || "Mot de passe modifié avec succès.");
      setAncienMotDePasse("");
      setNouveauMotDePasse("");
      setConfirmation("");
    } catch (err) {
      setErreur(err.response?.data?.message || "Impossible de modifier le mot de passe.");
    } finally {
      setChargement(false);
    }
  }

  return (
    <div className="change-password-overlay" onClick={onClose}>
      <div
        className="change-password-modal"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-labelledby="change-password-title"
      >
        <h2 id="change-password-title">Changer le mot de passe</h2>
        <p className="change-password-hint">
          Le nouveau mot de passe doit contenir au moins 8 caractères.
        </p>

        <form onSubmit={handleSubmit}>
          <div className="change-password-field">
            <label>Ancien mot de passe</label>
            <input
              type="password"
              value={ancienMotDePasse}
              onChange={(e) => setAncienMotDePasse(e.target.value)}
              required
              autoComplete="current-password"
            />
          </div>

          <div className="change-password-field">
            <label>Nouveau mot de passe</label>
            <input
              type="password"
              value={nouveauMotDePasse}
              onChange={(e) => setNouveauMotDePasse(e.target.value)}
              required
              minLength={8}
              autoComplete="new-password"
            />
          </div>

          <div className="change-password-field">
            <label>Confirmer le nouveau mot de passe</label>
            <input
              type="password"
              value={confirmation}
              onChange={(e) => setConfirmation(e.target.value)}
              required
              minLength={8}
              autoComplete="new-password"
            />
          </div>

          {erreur && <p className="change-password-erreur">{erreur}</p>}
          {succes && <p className="change-password-succes">{succes}</p>}

          <div className="change-password-actions">
            <button type="button" className="btn-secondaire" onClick={onClose}>
              Fermer
            </button>
            <button type="submit" className="btn-primaire" disabled={chargement}>
              {chargement ? "Modification..." : "Enregistrer"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default ChangePasswordModal;
