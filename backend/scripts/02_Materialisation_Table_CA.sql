-- ============================================================================
-- MATÉRIALISATION DE vw_ca_dashboard EN TABLE PHYSIQUE
-- Objectif : remplacer les recalculs coûteux de la vue (UNION ALL + JOIN
-- répétés à chaque requête) par une lecture simple sur une table indexée,
-- rafraîchie périodiquement plutôt qu'à chaque appel.
-- ============================================================================


-- ============================================================================
-- 1. TABLE PHYSIQUE — mêmes colonnes que vw_ca_dashboard
-- ============================================================================
CREATE TABLE IF NOT EXISTS t_ca_transactions (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,

    date_jour                   DATE,
    annee                       INT,
    mois                        INT,
    jour                        INT,

    shop_id                     VARCHAR(20),
    agence_nom                  VARCHAR(150),
    type_agence                 VARCHAR(50),
    ville                       VARCHAR(100),
    region                      VARCHAR(100),
    type_source                 VARCHAR(20),

    company_id                  VARCHAR(20),
    company_name                VARCHAR(150),

    produit_source               VARCHAR(100),
    produit                       VARCHAR(100),
    famille_produit               VARCHAR(50),
    product_type                 VARCHAR(20),

    source_base                 VARCHAR(20),

    ca_ttc                      DECIMAL(18,3),
    ca_ht                       DECIMAL(18,3),
    commission_ttc               DECIMAL(18,3),
    commission_ht                DECIMAL(18,3),
    reste_ttc                   DECIMAL(18,3),
    reste_ht                    DECIMAL(18,3),

    amount_mad                  DECIMAL(18,2),
    reference_id                 VARCHAR(30)

) ENGINE=InnoDB;

-- Index adaptés aux filtres réellement utilisés par le Dashboard
CREATE INDEX idx_tca_annee_mois   ON t_ca_transactions(annee, mois);
CREATE INDEX idx_tca_region       ON t_ca_transactions(region);
CREATE INDEX idx_tca_type_agence  ON t_ca_transactions(type_agence);
CREATE INDEX idx_tca_produit      ON t_ca_transactions(produit);
CREATE INDEX idx_tca_company      ON t_ca_transactions(company_name);
CREATE INDEX idx_tca_product_type ON t_ca_transactions(product_type);
CREATE INDEX idx_tca_reference    ON t_ca_transactions(reference_id);


-- ============================================================================
-- 2. PROCÉDURE STOCKÉE DE RAFRAÎCHISSEMENT
-- ============================================================================
DELIMITER $$

CREATE PROCEDURE sp_rafraichir_ca_transactions()
BEGIN
    -- TRUNCATE plutôt que DELETE : instantané, pas de journalisation ligne
    -- par ligne, et réinitialise l'auto-increment proprement
    TRUNCATE TABLE t_ca_transactions;

    INSERT INTO t_ca_transactions (
        date_jour, annee, mois, jour,
        shop_id, agence_nom, type_agence, ville, region, type_source,
        company_id, company_name,
        produit_source, produit, famille_produit, product_type,
        source_base,
        ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
        amount_mad, reference_id
    )
    SELECT
        Date_trs, annee, mois, jour,
        Shop_id, agence_nom, type_agence, ville, region, type_source,
        Company_ID, Company_Name,
        produit_source, produit, famille_produit, Product_Type,
        source_base,
        ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
        Amount_Mad, Reference_ID
    FROM vw_ca_dashboard;

END$$

DELIMITER ;

-- Premier remplissage immédiat (à exécuter une fois après création)
CALL sp_rafraichir_ca_transactions();

-- Vérification rapide
SELECT COUNT(*) AS nb_lignes_materialisees FROM t_ca_transactions;


-- ============================================================================
-- 3. RAFRAÎCHISSEMENT AUTOMATIQUE NOCTURNE (MySQL Event Scheduler)
-- ============================================================================

-- Vérifier/activer le planificateur d'événements (souvent désactivé par défaut)
SET GLOBAL event_scheduler = ON;

DELIMITER $$

CREATE EVENT IF NOT EXISTS evt_rafraichir_ca_nocturne
ON SCHEDULE EVERY 1 DAY
STARTS (TIMESTAMP(CURRENT_DATE) + INTERVAL 1 DAY + INTERVAL 2 HOUR)  -- 02h00 chaque nuit
DO
BEGIN
    CALL sp_rafraichir_ca_transactions();
END$$

DELIMITER ;

-- Pour changer la fréquence plus tard, il suffit de modifier cet EVENT,
-- par exemple pour toutes les heures :
-- ALTER EVENT evt_rafraichir_ca_nocturne ON SCHEDULE EVERY 1 HOUR;


-- ============================================================================
-- 4. VÉRIFICATIONS UTILES
-- ============================================================================

-- Voir si l'event scheduler est bien actif
SHOW VARIABLES LIKE 'event_scheduler';

-- Voir les events planifiés et leur prochaine exécution
SHOW EVENTS;

-- Comparer rapidement les totaux table vs vue, pour valider la cohérence
SELECT 'table' AS source, SUM(ca_ttc) AS ca_total, COUNT(*) AS nb FROM t_ca_transactions WHERE annee=2026 AND mois=1
UNION ALL
SELECT 'vue', SUM(ca_ttc), COUNT(*) FROM vw_ca_dashboard WHERE annee=2026 AND mois=1;
