-- =============================================================================
-- Commissions + enrichissement 2025 pour tests complets (Détail A-1, Rapport Global,
-- Analyse temporelle, Comparaison, Produits, Réseau)
--
-- Exécution PowerShell :
--   Get-Content "C:\Users\XENOMEX\App_CA\backend\scripts\seed_commissions_test_2025.sql" -Raw | C:\xampp\mysql\bin\mysql.exe -u root dc_data
-- =============================================================================

USE dc_data;

-- -----------------------------------------------------------------------------
-- 1) Correspondance SIM2025_ -> référence source 2026
-- -----------------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS map_sim_2025;

CREATE TEMPORARY TABLE map_sim_2025 AS
SELECT
    t.reference_id AS new_ref,
    t2.reference_id AS src_ref,
    t.source_base
FROM t_ca_transactions t
INNER JOIN t_ca_transactions t2
    ON t2.id = CAST(SUBSTRING(t.reference_id, 9) AS UNSIGNED)
WHERE t.reference_id LIKE 'SIM2025_%';

ALTER TABLE map_sim_2025 ADD INDEX idx_src_ref (src_ref);
ALTER TABLE map_sim_2025 ADD INDEX idx_new_ref (new_ref);

-- -----------------------------------------------------------------------------
-- 2) Commissions base1 (commission_table_dp)
-- -----------------------------------------------------------------------------
DELETE FROM commission_table_dp WHERE Reference_ID LIKE 'SIM2025_%';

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
    REPLACE(c.Date_trs, '2026', '2025'), c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3,
    REPLACE(c.PRIVATE_DATA_4, '2026', '2025')
FROM commission_table_dp c
INNER JOIN map_sim_2025 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base1';

-- -----------------------------------------------------------------------------
-- 3) Commissions base2 (commission_table)
-- -----------------------------------------------------------------------------
DELETE FROM commission_table WHERE Reference_ID LIKE 'SIM2025_%';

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
    REPLACE(c.Date_trs, '2026', '2025'), c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3,
    REPLACE(c.PRIVATE_DATA_4, '2026', '2025')
FROM commission_table c
INNER JOIN map_sim_2025 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base2';

-- -----------------------------------------------------------------------------
-- 4) Enrichir 2025 : ~2 500 transactions par mois (fév–août) pour graphiques
--    (évite un pic uniquement en janvier)
-- -----------------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS map_mois_2025;

CREATE TEMPORARY TABLE map_mois_2025 AS
SELECT
    t.id AS src_id,
    t.reference_id AS src_ref,
    t.source_base,
    t.mois AS src_mois,
    CONCAT('SIM25M', LPAD(t.mois, 2, '0'), '_', LPAD(t.id, 10, '0')) AS new_ref
FROM t_ca_transactions t
WHERE t.annee = 2026
  AND t.mois BETWEEN 2 AND 8
  AND t.id IN (
      SELECT id FROM (
          SELECT id,
                 ROW_NUMBER() OVER (PARTITION BY mois ORDER BY id) AS rn
          FROM t_ca_transactions
          WHERE annee = 2026 AND mois BETWEEN 2 AND 8
      ) ranked
      WHERE rn <= 2500
  );

DELETE FROM t_ca_transactions WHERE reference_id LIKE 'SIM25M%';
DELETE FROM commission_table_dp WHERE Reference_ID LIKE 'SIM25M%';
DELETE FROM commission_table WHERE Reference_ID LIKE 'SIM25M%';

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
INNER JOIN map_mois_2025 m ON m.src_id = t.id;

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
    REPLACE(c.Date_trs, '2026', '2025'), c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3,
    REPLACE(c.PRIVATE_DATA_4, '2026', '2025')
FROM commission_table_dp c
INNER JOIN map_mois_2025 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base1';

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
    REPLACE(c.Date_trs, '2026', '2025'), c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3,
    REPLACE(c.PRIVATE_DATA_4, '2026', '2025')
FROM commission_table c
INNER JOIN map_mois_2025 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base2';

-- -----------------------------------------------------------------------------
-- 5) Vérifications
-- -----------------------------------------------------------------------------
SELECT 'Transactions 2025' AS indicateur, COUNT(*) AS valeur
FROM t_ca_transactions WHERE annee = 2025
UNION ALL
SELECT 'Commissions DP SIM', COUNT(*) FROM commission_table_dp
WHERE Reference_ID LIKE 'SIM2025_%' OR Reference_ID LIKE 'SIM25M%'
UNION ALL
SELECT 'Commissions SIM', COUNT(*) FROM commission_table
WHERE Reference_ID LIKE 'SIM2025_%' OR Reference_ID LIKE 'SIM25M%';

SELECT mois, COUNT(*) AS nb
FROM t_ca_transactions
WHERE annee = 2025
GROUP BY mois
ORDER BY mois;

SELECT
    COUNT(DISTINCT region) AS regions,
    COUNT(DISTINCT produit) AS produits,
    COUNT(DISTINCT product_type) AS types_produit,
    COUNT(DISTINCT shop_id) AS shops
FROM t_ca_transactions
WHERE annee = 2025;

DROP TEMPORARY TABLE IF EXISTS map_sim_2025;
DROP TEMPORARY TABLE IF EXISTS map_mois_2025;
