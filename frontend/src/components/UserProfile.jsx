import { useState, useRef, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { logout, getNomComplet, getNomUtilisateur } from "../services/authService";
import ChangePasswordModal from "./ChangePasswordModal";
import "./UserProfile.css";

function UserProfile() {
  const [ouvert, setOuvert] = useState(false);
  const [modalMotDePasse, setModalMotDePasse] = useState(false);
  const menuRef = useRef(null);
  const navigate = useNavigate();

  const nomComplet = getNomComplet() || "Utilisateur";
  const initiales = nomComplet
    .split(" ")
    .map((mot) => mot.charAt(0))
    .slice(0, 2)
    .join("")
    .toUpperCase();

  useEffect(() => {
    function handleClickOutside(e) {
      if (menuRef.current && !menuRef.current.contains(e.target)) {
        setOuvert(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  function handleLogout() {
    logout();
    navigate("/login");
  }

  function ouvrirModalMotDePasse() {
    setOuvert(false);
    setModalMotDePasse(true);
  }

  return (
    <>
      <div className="user-profile" ref={menuRef}>
        <button className="user-profile-trigger" onClick={() => setOuvert(!ouvert)}>
          <span className="user-avatar">{initiales}</span>
          <span className="user-name">{nomComplet}</span>
          <span className="user-chevron">{ouvert ? "▲" : "▼"}</span>
        </button>

        {ouvert && (
          <div className="user-profile-menu">
            <div className="user-profile-menu-header">
              <span className="user-avatar large">{initiales}</span>
              <div>
                <p className="menu-nom">{nomComplet}</p>
                <p className="menu-username">{getNomUtilisateur()}</p>
              </div>
            </div>
            <button
              type="button"
              className="user-profile-menu-item user-profile-menu-item-action"
              onClick={ouvrirModalMotDePasse}
            >
              Changer le mot de passe
            </button>
            <button
              type="button"
              className="user-profile-menu-item user-profile-menu-item-danger"
              onClick={handleLogout}
            >
              Déconnexion
            </button>
          </div>
        )}
      </div>

      {modalMotDePasse && (
        <ChangePasswordModal onClose={() => setModalMotDePasse(false)} />
      )}
    </>
  );
}

export default UserProfile;
