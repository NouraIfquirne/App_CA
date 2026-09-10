-- =============================================================================
-- Données test — février 2026 (~50 000 lignes)
-- Copie un échantillon de janvier 2026 vers février 2026 (dates étalées sur le mois).
-- Préfixe SIM2026FEB_ pour suppression facile ensuite.
--
-- Exécution :
--   Get-Content "...\seed_fevrier_2026.sql" -Raw | C:\xampp\mysql\bin\mysql.exe -u root dc_data
-- =============================================================================

USE dc_data;

-- Nettoyage réexécution
DELETE FROM commission_table_dp WHERE Reference_ID LIKE 'SIM2026FEB_%';
DELETE FROM commission_table WHERE Reference_ID LIKE 'SIM2026FEB_%';
DELETE FROM t_ca_transactions WHERE reference_id LIKE 'SIM2026FEB_%';

DROP TEMPORARY TABLE IF EXISTS map_sim_fev_2026;

CREATE TEMPORARY TABLE map_sim_fev_2026 AS
SELECT
    id AS src_id,
    reference_id AS src_ref,
    source_base,
    NTILE(28) OVER (ORDER BY id) AS jour_fev,
    CONCAT('SIM2026FEB_', LPAD(id, 10, '0')) AS new_ref
FROM t_ca_transactions
WHERE annee = 2026
  AND mois = 1
  AND reference_id NOT LIKE 'SIM2025_%'
  AND reference_id NOT LIKE 'SIM2026FEB_%'
LIMIT 50000;

INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour,
    shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT
    STR_TO_DATE(CONCAT('2026-02-', LPAD(m.jour_fev, 2, '0')), '%Y-%m-%d'),
    2026,
    2,
    m.jour_fev,
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, m.new_ref
FROM t_ca_transactions t
INNER JOIN map_sim_fev_2026 m ON m.src_id = t.id;

-- Commissions (base1) pour Rapport Global / Détail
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
    CONCAT('2026-02-', LPAD(m.jour_fev, 2, '0')), c.Product, c.Product_Type, m.new_ref, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3, c.PRIVATE_DATA_4
FROM commission_table_dp c
INNER JOIN map_sim_fev_2026 m ON m.src_ref = c.Reference_ID
WHERE m.source_base = 'base1';

-- Vérification
SELECT mois, COUNT(*) AS nb, ROUND(SUM(ca_ttc), 0) AS ca_ttc
FROM t_ca_transactions
WHERE annee = 2026
GROUP BY mois
ORDER BY mois;

SELECT jour, COUNT(*) AS nb
FROM t_ca_transactions
WHERE annee = 2026 AND mois = 2
GROUP BY jour
ORDER BY jour
LIMIT 5;
