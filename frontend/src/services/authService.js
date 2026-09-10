import axios from "axios";
import apiClient from "./apiClient";

const API_URL = "http://localhost:8080/api/auth";

export async function login(nomUtilisateur, motDePasse) {
  const reponse = await axios.post(`${API_URL}/login`, {
    nomUtilisateur,
    motDePasse,
  });

  localStorage.setItem("token", reponse.data.token);
  localStorage.setItem("nomUtilisateur", reponse.data.nomUtilisateur);
  localStorage.setItem("nomComplet", reponse.data.nomComplet);

  return reponse.data;
}

export function logout() {
  localStorage.removeItem("token");
  localStorage.removeItem("nomUtilisateur");
  localStorage.removeItem("nomComplet");
}

export function getToken() {
  return localStorage.getItem("token");
}

export function estConnecte() {
  return !!getToken();
}

export function getNomComplet() {
  return localStorage.getItem("nomComplet");
}

export function getNomUtilisateur() {
  return localStorage.getItem("nomUtilisateur");
}

export async function verifierSession() {
  if (!getToken()) return false;

  try {
    const reponse = await axios.get(`${API_URL}/me`, {
      headers: { Authorization: `Bearer ${getToken()}` },
    });
    localStorage.setItem("nomUtilisateur", reponse.data.nomUtilisateur);
    localStorage.setItem("nomComplet", reponse.data.nomComplet);
    return true;
  } catch (err) {
    if (!err.response) {
      // Backend injoignable : on garde la session locale (évite déconnexion sur /detail)
      return true;
    }
    if (err.response.status === 401) {
      logout();
      return false;
    }
    logout();
    return false;
  }
}

export async function changePassword(ancienMotDePasse, nouveauMotDePasse) {
  const reponse = await apiClient.post("/auth/change-password", {
    ancienMotDePasse,
    nouveauMotDePasse,
  });
  return reponse.data;
}
