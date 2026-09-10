import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { BarChart3, MapPin, Store } from "lucide-react";
import { login } from "../services/authService";
import BrandLogo from "../components/BrandLogo";
import loginHero from "../assets/login-hero.png";
import "./Login.css";

const POINTS_FORTS = [
  { icon: BarChart3, text: "Tableaux de bord et analyses en temps réel" },
  { icon: MapPin, text: "Vision géographique du réseau et des régions" },
  { icon: Store, text: "Suivi détaillé par point de vente (PDV)" },
];

function Login() {
  const [nomUtilisateur, setNomUtilisateur] = useState("");
  const [motDePasse, setMotDePasse] = useState("");
  const [erreur, setErreur] = useState("");
  const [chargement, setChargement] = useState(false);
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setErreur("");
    setChargement(true);

    try {
      await login(nomUtilisateur, motDePasse);
      navigate("/");
    } catch (err) {
      const message = err.response?.data?.message;
      setErreur(message || "Nom d'utilisateur ou mot de passe incorrect.");
    } finally {
      setChargement(false);
    }
  }

  return (
    <div className="login-page">
      <aside
        className="login-hero"
        style={{ backgroundImage: `url(${loginHero})` }}
        aria-hidden="true"
      >
        <div className="login-hero-overlay" />
        <div className="login-hero-content">
          <p className="login-hero-badge">Plateforme analytique</p>
          <h2 className="login-hero-title">
            Pilotez votre chiffre d&apos;affaires avec précision
          </h2>
          <p className="login-hero-desc">
            Centralisez vos indicateurs commerciaux, comparez vos performances
            et prenez des décisions éclairées pour l&apos;ensemble de votre réseau.
          </p>
          <ul className="login-hero-features">
            {POINTS_FORTS.map(({ icon: Icon, text }) => (
              <li key={text}>
                <span className="login-hero-feature-icon">
                  <Icon size={18} strokeWidth={2} />
                </span>
                {text}
              </li>
            ))}
          </ul>
        </div>
      </aside>

      <main className="login-panel">
        <form className="login-card" onSubmit={handleSubmit}>
          <BrandLogo variant="login" className="brand-logo-img--login" />
          <h1>
            Damane<span className="accent">Cash</span>
          </h1>
          <p className="login-subtitle">Connectez-vous à votre espace de suivi</p>

          <div className="login-field">
            <label htmlFor="login-user">Nom d&apos;utilisateur</label>
            <input
              id="login-user"
              type="text"
              value={nomUtilisateur}
              onChange={(e) => setNomUtilisateur(e.target.value)}
              placeholder="ex. admin"
              autoComplete="username"
              required
            />
          </div>

          <div className="login-field">
            <label htmlFor="login-password">Mot de passe</label>
            <input
              id="login-password"
              type="password"
              value={motDePasse}
              onChange={(e) => setMotDePasse(e.target.value)}
              placeholder="••••••••"
              autoComplete="current-password"
              required
            />
          </div>

          {erreur && <p className="login-error" role="alert">{erreur}</p>}

          <button type="submit" disabled={chargement}>
            {chargement ? "Connexion..." : "Se connecter"}
          </button>

          <p className="login-footer">Accès réservé aux utilisateurs autorisés</p>
        </form>
      </main>
    </div>
  );
}

export default Login;
