import { Navigate } from "react-router-dom";
import { estConnecte } from "../services/authService";

function RoutePublique({ children }) {
  if (estConnecte()) {
    return <Navigate to="/" replace />;
  }
  return children;
}

export default RoutePublique;
