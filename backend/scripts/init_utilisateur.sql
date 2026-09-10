-- Schéma table utilisateurs pour l'authentification JWT
CREATE TABLE IF NOT EXISTS utilisateurs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom_utilisateur VARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(150),
    email VARCHAR(150),
    actif TINYINT(1) DEFAULT 1,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Si la table est vide au premier démarrage du backend,
-- un compte admin / admin123 est créé automatiquement (AuthBootstrap).
