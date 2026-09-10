-- =============================================================================
-- Données de test exercice 2025 (page « Détail PDV A-1 »)
-- Base : dc_data
--
-- Pas besoin d'ALTER TABLE : la structure actuelle suffit.
-- Ce script copie un échantillon des transactions 2026 vers 2025
-- (dates reculées d'un an, nouveaux reference_id préfixés SIM2025_).
--
-- Exécution (XAMPP) :
--   C:\xampp\mysql\bin\mysql.exe -u root dc_data < backend\scripts\seed_donnees_test_2025.sql
--
-- Ou dans MySQL Workbench : ouvrir ce fichier et exécuter.
-- =============================================================================

USE dc_data;

-- -----------------------------------------------------------------------------
-- 0) État avant insertion
-- -----------------------------------------------------------------------------
SELECT annee, COUNT(*) AS nb_lignes, COUNT(DISTINCT shop_id) AS nb_shops
FROM t_ca_transactions
GROUP BY annee
ORDER BY annee;

-- -----------------------------------------------------------------------------
-- 1) Nettoyer une éventuelle simulation précédente (réexécution sans doublon)
-- -----------------------------------------------------------------------------
DELETE FROM commission_table_dp
WHERE Reference_ID LIKE 'SIM2025_%';

DELETE FROM commission_table
WHERE Reference_ID LIKE 'SIM2025_%';

DELETE FROM t_ca_transactions
WHERE reference_id LIKE 'SIM2025_%';

-- -----------------------------------------------------------------------------
-- 2) Table de correspondance id 2026 -> nouveau reference_id 2025
--    Ajuster la LIMIT pour plus ou moins de volume (ex. 50000, 100000).
-- -----------------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS map_sim_2025;

CREATE TEMPORARY TABLE map_sim_2025 AS
SELECT
    id AS src_id,
    reference_id AS src_ref,
    source_base,
    CONCAT('SIM2025_', LPAD(id, 10, '0')) AS new_ref
FROM t_ca_transactions
WHERE annee = 2026
  AND date_jour >= '2026-01-01'
  AND date_jour <= '2026-08-31'
LIMIT 20000;

-- -----------------------------------------------------------------------------
-- 3) Copier les transactions vers l'exercice 2025
-- -----------------------------------------------------------------------------
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour,
    shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT
    DATE_SUB(t.date_jour, INTERVAL 1 YEAR),
    2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, m.new_ref
FROM t_ca_transactions t
INNER JOIN map_sim_2025 m ON m.src_id = t.id;

-- -----------------------------------------------------------------------------
-- 4) Commissions (OPTIONNEL — lent sur grosses tables)
--    Décommentez les blocs 4 et 5 si vous testez aussi le Rapport Global.
--    Pour le tableau Détail PDV seul, les étapes 1-3 suffisent.
-- -----------------------------------------------------------------------------
/*
INSERT INTO commission_table_dp (
    Shop_type, Shop_id, Shop_Name, Ville, Company_ID, Company_Name,
    Date_trs, Product, Product_Type, Reference_ID, Orig_Country,
    Amount_Mad, Amount_Dev, Taux_Calcule, Taux_Valide,
    CMS_MAD, CMS_MAD_HT, SMS_Fee, CMS_DEV,
    Commission_Shop, Commission_Shop_HT, Fee_Mktg, Gain_change,
    CMS_TOTAL_Ratt_AP, CMS_TOTAL_Ratt_AP_HT, default_wallet,
    PRIVATE_DATA_1, PRIVATE_DATA_2, PRIVATE_DATA_3, PRIVATE_DATA_4
)
SELECT
    c.Shop_type, c.Shop_id, c.Shop_Name, c.Ville, c.Company_ID, c.Company_Name,
    c.Date_trs, c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3, c.PRIVATE_DATA_4
FROM commission_table_dp c
INNER JOIN map_sim_2025 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base1';

-- -----------------------------------------------------------------------------
-- 5) (Optionnel) Commissions base2 -> commission_table
-- -----------------------------------------------------------------------------
INSERT INTO commission_table (
    Shop_type, Shop_id, Shop_Name, Ville, Company_ID, Company_Name,
    Date_trs, Product, Product_Type, Reference_ID, Orig_Country,
    Amount_Mad, Amount_Dev, Taux_Calcule, Taux_Valide,
    CMS_MAD, CMS_MAD_HT, SMS_Fee, CMS_DEV,
    Commission_Shop, Commission_Shop_HT, Fee_Mktg, Gain_change,
    CMS_TOTAL_Ratt_AP, CMS_TOTAL_Ratt_AP_HT, default_wallet,
    PRIVATE_DATA_1, PRIVATE_DATA_2, PRIVATE_DATA_3, PRIVATE_DATA_4
)
SELECT
    c.Shop_type, c.Shop_id, c.Shop_Name, c.Ville, c.Company_ID, c.Company_Name,
    c.Date_trs, c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3, c.PRIVATE_DATA_4
FROM commission_table c
INNER JOIN map_sim_2025 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base2';
*/

-- -----------------------------------------------------------------------------
-- 5) Vérification après insertion
-- -----------------------------------------------------------------------------
SELECT annee, COUNT(*) AS nb_lignes, COUNT(DISTINCT shop_id) AS nb_shops,
       MIN(date_jour) AS du, MAX(date_jour) AS au
FROM t_ca_transactions
WHERE annee = 2025
GROUP BY annee;

/*
SELECT COUNT(*) AS nb_comm_dp_sim
FROM commission_table_dp
WHERE Reference_ID LIKE 'SIM2025_%';

SELECT COUNT(*) AS nb_comm_sim
FROM commission_table
WHERE Reference_ID LIKE 'SIM2025_%';
*/

DROP TEMPORARY TABLE IF EXISTS map_sim_2025;
