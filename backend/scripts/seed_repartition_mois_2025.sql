-- Répartition mensuelle 2025 (février–août) pour graphiques temporelle / comparaison
USE dc_data;

DELETE FROM commission_table_dp WHERE Reference_ID LIKE 'SIM25M%';
DELETE FROM commission_table WHERE Reference_ID LIKE 'SIM25M%';
DELETE FROM t_ca_transactions WHERE reference_id LIKE 'SIM25M%';

-- Février
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M02_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 2
LIMIT 2500;

-- Mars
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M03_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 3
LIMIT 2500;

-- Avril
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M04_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 4
LIMIT 2500;

-- Mai
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M05_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 5
LIMIT 2500;

-- Juin
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M06_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 6
LIMIT 2500;

-- Juillet
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M07_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 7
LIMIT 2500;

-- Août
INSERT INTO t_ca_transactions (
    date_jour, annee, mois, jour, shop_id, agence_nom, type_agence, ville, region, type_source,
    company_id, company_name, produit_source, produit, famille_produit, product_type,
    source_base, ca_ttc, ca_ht, commission_ttc, commission_ht, reste_ttc, reste_ht,
    amount_mad, reference_id
)
SELECT DATE_SUB(t.date_jour, INTERVAL 1 YEAR), 2025,
    MONTH(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)), DAY(DATE_SUB(t.date_jour, INTERVAL 1 YEAR)),
    t.shop_id, t.agence_nom, t.type_agence, t.ville, t.region, t.type_source,
    t.company_id, t.company_name, t.produit_source, t.produit, t.famille_produit, t.product_type,
    t.source_base, t.ca_ttc, t.ca_ht, t.commission_ttc, t.commission_ht, t.reste_ttc, t.reste_ht,
    t.amount_mad, CONCAT('SIM25M08_', LPAD(t.id, 10, '0'))
FROM t_ca_transactions t
WHERE t.annee = 2026 AND t.mois = 8
LIMIT 2500;

-- Commissions pour toutes les lignes SIM25M*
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
    REPLACE(c.Date_trs, '2026', '2025'), c.Product, c.Product_Type, t.reference_id, c.Orig_Country,
    c.Amount_Mad, c.Amount_Dev, c.Taux_Calcule, c.Taux_Valide,
    c.CMS_MAD, c.CMS_MAD_HT, c.SMS_Fee, c.CMS_DEV,
    c.Commission_Shop, c.Commission_Shop_HT, c.Fee_Mktg, c.Gain_change,
    c.CMS_TOTAL_Ratt_AP, c.CMS_TOTAL_Ratt_AP_HT, c.default_wallet,
    c.PRIVATE_DATA_1, c.PRIVATE_DATA_2, c.PRIVATE_DATA_3,
    REPLACE(c.PRIVATE_DATA_4, '2026', '2025')
FROM t_ca_transactions t
INNER JOIN t_ca_transactions t2
    ON t2.id = CAST(SUBSTRING(t.reference_id, 10) AS UNSIGNED)
INNER JOIN commission_table_dp c ON c.Reference_ID = t2.reference_id
WHERE t.reference_id LIKE 'SIM25M%'
  AND t.source_base = 'base1';

SELECT mois, COUNT(*) AS nb FROM t_ca_transactions WHERE annee = 2025 GROUP BY mois ORDER BY mois;
