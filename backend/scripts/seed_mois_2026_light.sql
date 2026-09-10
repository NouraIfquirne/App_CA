-- =============================================================================
-- Données test légères 2026 — ~2 518 lignes / mois (mois 2 à 12)
-- Cible : volume proche de mars 2025 (nb ≈ 2 518, ca_ttc ≈ 32 k)
-- Préfixe SIM2026Mxx_ — sans commissions (rapide, suffisant pour graphiques)
--
-- Exécution :
--   Get-Content "...\seed_mois_2026_light.sql" -Raw | C:\xampp\mysql\bin\mysql.exe -u root dc_data
-- =============================================================================

USE dc_data;

SET @lignes_par_mois = 2518;

-- Nettoyage simulations 2026 précédentes
DELETE FROM commission_table_dp WHERE Reference_ID LIKE 'SIM2026%';
DELETE FROM commission_table WHERE Reference_ID LIKE 'SIM2026%';
DELETE FROM t_ca_transactions WHERE reference_id LIKE 'SIM2026%';

-- Échantillon source : janvier 2026 réel (11 mois × 2518 lignes)
DROP TEMPORARY TABLE IF EXISTS src_jan_2026;

CREATE TEMPORARY TABLE src_jan_2026 AS
SELECT
    id,
    reference_id,
    source_base,
    ROW_NUMBER() OVER (ORDER BY id) AS rn
FROM t_ca_transactions
WHERE annee = 2026
  AND mois = 1
  AND reference_id NOT LIKE 'SIM%'
LIMIT 27698;

ALTER TABLE src_jan_2026 ADD INDEX idx_rn (rn);

-- -----------------------------------------------------------------------------
-- Mois 2 (février, 28 jours)
-- -----------------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS map_m02;
CREATE TEMPORARY TABLE map_m02 AS
SELECT
    s.id AS src_id,
    s.reference_id AS src_ref,
    s.source_base,
    NTILE(28) OVER (ORDER BY s.id) AS jour_mois,
    CONCAT('SIM2026M02_', LPAD(s.id, 10, '0')) AS new_ref
FROM src_jan_2026 s
WHERE s.rn BETWEEN 1 AND @lignes_par_mois;

INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour,
    shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT
    STR_TO_DATE(CONCAT('2026-02-', LPAD(m.jour_mois, 2, '0')), '%Y-%m-%d'),
    2026, 2, m.jour_mois,
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, m.new_ref
FROM t_ca_transactions t
INNER JOIN map_m02 m ON m.src_id = t.id;

-- -----------------------------------------------------------------------------
-- Mois 3 (mars, 31 jours)
-- -----------------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS map_m03;
CREATE TEMPORARY TABLE map_m03 AS
SELECT
    s.id AS src_id,
    s.reference_id AS src_ref,
    s.source_base,
    NTILE(31) OVER (ORDER BY s.id) AS jour_mois,
    CONCAT('SIM2026M03_', LPAD(s.id, 10, '0')) AS new_ref
FROM src_jan_2026 s
WHERE s.rn BETWEEN 2519 AND 5036;

INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour,
    shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT
    STR_TO_DATE(CONCAT('2026-03-', LPAD(m.jour_mois, 2, '0')), '%Y-%m-%d'),
    2026, 3, m.jour_mois,
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, m.new_ref
FROM t_ca_transactions t
INNER JOIN map_m03 m ON m.src_id = t.id;

-- -----------------------------------------------------------------------------
-- Mois 4 à 12 (génération via procédure temporaire)
-- -----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS seed_mois_2026_light;

DELIMITER //
CREATE PROCEDURE seed_mois_2026_light()
BEGIN
    DECLARE m INT DEFAULT 4;
    DECLARE debut INT;
    DECLARE fin INT;
    DECLARE nb_jours INT;

    WHILE m <= 12 DO
        SET debut = ((m - 2) * @lignes_par_mois) + 1;
        SET fin = (m - 1) * @lignes_par_mois;
        SET nb_jours = DAY(LAST_DAY(STR_TO_DATE(CONCAT('2026-', LPAD(m, 2, '0'), '-01'), '%Y-%m-%d')));

        SET @sql_drop = CONCAT('DROP TEMPORARY TABLE IF EXISTS map_m', LPAD(m, 2, '0'));
        PREPARE stmt FROM @sql_drop;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;

        SET @sql_map = CONCAT(
            'CREATE TEMPORARY TABLE map_m', LPAD(m, 2, '0'), ' AS ',
            'SELECT s.id AS src_id, s.reference_id AS src_ref, s.source_base, ',
            'NTILE(', nb_jours, ') OVER (ORDER BY s.id) AS jour_mois, ',
            'CONCAT(''SIM2026M', LPAD(m, 2, '0'), '_'', LPAD(s.id, 10, ''0'')) AS new_ref ',
            'FROM src_jan_2026 s WHERE s.rn BETWEEN ', debut, ' AND ', fin
        );
        PREPARE stmt FROM @sql_map;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;

        SET @sql_ins = CONCAT(
            'INSERT INTO t_ca_transactions (',
            'date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source, ',
            'company_id, company_name, produit_source, produit, famille_produit, product_type, ',
            'source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht, amount_mad, reference_id) ',
            'SELECT STR_TO_DATE(CONCAT(''2026-', LPAD(m, 2, '0'), '-'', LPAD(map.jour_mois, 2, ''0'')), ''%Y-%m-%d''), ',
            '2026, ', m, ', map.jour_mois, ',
            't.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source, ',
            't.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type, ',
            't.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht, ',
            't.amount_mad, map.new_ref ',
            'FROM t_ca_transactions t ',
            'INNER JOIN map_m', LPAD(m, 2, '0'), ' map ON map.src_id = t.id'
        );
        PREPARE stmt FROM @sql_ins;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;

        SET m = m + 1;
    END WHILE;
END //
DELIMITER ;

CALL seed_mois_2026_light();
DROP PROCEDURE IF EXISTS seed_mois_2026_light;

-- Vérification
SELECT mois, COUNT(*) AS nb, ROUND(SUM(ca_ttc), 0) AS ca_ttc
FROM t_ca_transactions
WHERE annee = 2026
GROUP BY mois
ORDER BY mois;

DROP TEMPORARY TABLE IF EXISTS src_jan_2026;
