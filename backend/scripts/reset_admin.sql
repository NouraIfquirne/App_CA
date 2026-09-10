-- Réinitialise le mot de passe admin à admin123 (BCrypt)
-- Exécuter si la connexion admin échoue après un import SQL incorrect.
-- Préférez redémarrer le backend (AuthBootstrap répare automatiquement si app.auth.sync-default-admin=true).

DELETE FROM utilisateurs WHERE nom_utilisateur = 'admin';

-- Le compte sera recréé au prochain démarrage du backend avec admin / admin123
