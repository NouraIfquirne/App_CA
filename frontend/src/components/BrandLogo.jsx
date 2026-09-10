import logo from "../assets/logo.png";
import "./BrandLogo.css";

const TAILLES = {
  sidebar: 40,
  login: 72,
};

function BrandLogo({ variant = "sidebar", className = "" }) {
  const taille = TAILLES[variant] ?? TAILLES.sidebar;

  return (
    <img
      src={logo}
      alt="DamaneCash"
      className={`brand-logo-img ${className}`}
      width={taille}
      height={taille}
    />
  );
}

export default BrandLogo;
