import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import { estConnecte, verifierSession } from "../services/authService";

function RouteProtegee({ children }) {
  const [etat, setEtat] = useState("chargement");

  useEffect(() => {
    let annule = false;

    if (!estConnecte()) {
      setEtat("refuse");
      return;
    }

    verifierSession().then((valide) => {
      if (!annule) {
        setEtat(valide ? "autorise" : "refuse");
      }
    });

    return () => { annule = true; };
  }, []);

  if (etat === "chargement") {
    return (
      <div className="auth-chargement">
        <p>Vérification de la session...</p>
      </div>
    );
  }

  if (etat === "refuse") {
    return <Navigate to="/login" replace />;
  }

  return children;
}

export default RouteProtegee;
