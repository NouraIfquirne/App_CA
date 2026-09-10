import axios from "axios";
import { getToken, logout } from "./authService";

const apiClient = axios.create({
  baseURL: "http://localhost:8080/api",
  timeout: 120000,
});

// Intercepteur de requête : ajoute automatiquement le token JWT
// à chaque appel, sans avoir à le faire manuellement à chaque fois
apiClient.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Intercepteur de réponse : si le serveur renvoie 401 (token expiré
// ou invalide), on déconnecte automatiquement et on renvoie vers /login
apiClient.interceptors.response.use(
  (reponse) => reponse,
  (erreur) => {
    if (erreur.response?.status === 401) {
      logout();
      window.location.href = "/login";
    }
    return Promise.reject(erreur);
  }
);

export default apiClient;