-- ============================================================================
-- VUES SQL FONDATRICES — DAMANE CASH
-- À exécuter sur la base contenant commission_table_dp, commission_table,
-- agencies et dp.agent_ad (adapter le nom de schéma dp.agent_ad si besoin).
--
-- Remplace l'ancienne approche ETL Pentaho : toute la logique de
-- consolidation est ici portée par des vues SQL (UNION ALL + calculs).
-- ============================================================================


-- ============================================================================
-- 1. RÉFÉRENTIEL PRODUIT — normalisation des libellés (ex. MoneyGram/Money Gram)
-- ============================================================================
-- Table de correspondance, à peupler et enrichir au fil de l'eau.
CREATE TABLE IF NOT EXISTS ref_product_mapping (
    product_source     VARCHAR(100) NOT NULL,
    product_normalise   VARCHAR(100) NOT NULL,
    famille_produit      VARCHAR(50)  NOT NULL,
    PRIMARY KEY (product_source)
) ENGINE=InnoDB;

INSERT INTO ref_product_mapping (product_source, product_normalise, famille_produit) VALUES
('Paiement Facture_DP', 'Paiement Facture_DP', 'Paiement mobile'),
('CASH OUT DP',         'CASH OUT DP',         'Paiement mobile'),
('CASH IN DP',          'CASH IN DP',          'Paiement mobile'),
('AIR_TIME_VIREMENT',   'AIR_TIME_VIREMENT',   'Paiement mobile'),
('MandatExpress IN',    'MandatExpress IN',    'Transfert national'),
('MandatExpress OUT',   'MandatExpress OUT',   'Transfert national'),
('RIA',                 'RIA',                 'Transfert international'),
('MoneyGram',           'MoneyGram',           'Transfert international'),
('Money Gram',          'MoneyGram',           'Transfert international'),
('WorldRemit',          'WorldRemit',          'Transfert international'),
('Western Union',       'Western Union',       'Transfert international'),
('DIRHAM EXPRESS',      'DIRHAM EXPRESS',      'Transfert international'),
('AIDE-SOCIALE-DIRECTE','AIDE-SOCIALE-DIRECTE','Aide sociale / Gouvernemental'),
('CNSS',                'CNSS',                'Aide sociale / Gouvernemental')
ON DUPLICATE KEY UPDATE product_normalise = VALUES(product_normalise), famille_produit = VALUES(famille_produit);

-- Valeur par défaut pour tout produit non encore répertorié
INSERT INTO ref_product_mapping (product_source, product_normalise, famille_produit)
VALUES ('_NON_MAPPE_', '_NON_MAPPE_', 'Non classé')
ON DUPLICATE KEY UPDATE product_normalise = VALUES(product_normalise);


-- ============================================================================
-- 2. VUE — TRANSACTIONS UNIFIÉES (remplace l'ETL : UNION ALL des deux bases)
-- ============================================================================
CREATE OR REPLACE VIEW vw_transactions_globales AS
SELECT
    Shop_id,
    Company_ID,
    Company_Name,
    Date_trs,
    Product,
    Product_Type,
    Reference_ID,
    Orig_Country,
    Amount_Mad,
    Amount_Dev,
    CMS_MAD,
    CMS_MAD_HT,
    CMS_TOTAL_Ratt_AP,
    CMS_TOTAL_Ratt_AP_HT,
    (CMS_MAD    - CMS_TOTAL_Ratt_AP)    AS reste_ttc,
    (CMS_MAD_HT - CMS_TOTAL_Ratt_AP_HT) AS reste_ht,
    'base1' AS source_base
FROM commission_table_dp

UNION ALL

SELECT
    Shop_id,
    Company_ID,
    Company_Name,
    Date_trs,
    Product,
    Product_Type,
    Reference_ID,
    Orig_Country,
    Amount_Mad,
    Amount_Dev,
    CMS_MAD,
    CMS_MAD_HT,
    CMS_TOTAL_Ratt_AP,
    CMS_TOTAL_Ratt_AP_HT,
    (CMS_MAD    - CMS_TOTAL_Ratt_AP)    AS reste_ttc,
    (CMS_MAD_HT - CMS_TOTAL_Ratt_AP_HT) AS reste_ht,
    'base2' AS source_base
FROM commission_table;

-- Pourquoi UNION ALL et pas UNION : les deux tables ne peuvent pas produire
-- de lignes strictement identiques (Reference_ID diffère toujours), donc la
-- déduplication de UNION est un coût inutile ici. UNION ALL est plus rapide.


-- ============================================================================
-- 3. VUE — RÉFÉRENTIEL AGENCE UNIFIÉ (agencies + agent_ad)
-- ============================================================================
CREATE OR REPLACE VIEW vw_dim_agence AS
SELECT
    Shop_ID                AS point_vente_id,
    Shop_Name               AS nom,
    Shop_Type                AS type_agence,
    Ville,
    Region_ID,
    Region_Name              AS region,
    Company_ID,
    Company_Name,
    Latitude,
    Longtitude               AS Longitude,
    Shop_status              AS statut,
    'AGENCE'                 AS type_source
FROM agencies

UNION ALL

SELECT
    ag.Identifiant            AS point_vente_id,
    ag.Name_Detaillant         AS nom,
    ag.Type_Agent               AS type_agence,
    ag.VILLE_LIBELLE            AS Ville,
    a.Region_ID,
    a.Region_Name                AS region,
    NULL                          AS Company_ID,
    ag.`Master Détaillant`      AS Company_Name,
    ag.LATITUDE,
    ag.LONGITUDE,
    ag.Shop_Statut_Dét          AS statut,
    'DETAILLANT'                  AS type_source
FROM `dp.agent_ad` ag
LEFT JOIN agencies a ON ag.`ID Rattachement` = a.Identifiant_DP;

-- Couverture confirmée : ~98,8 % des Shop_id réellement présents dans les
-- transactions trouvent une correspondance dans cette vue (agencies + agent_ad
-- réunis). Le résidu (~37 Shop_id) apparaîtra comme "Agence non identifiée"
-- après la jointure avec vw_transactions_globales (LEFT JOIN, cf. vue finale).


-- ============================================================================
-- 4. VUE FINALE — CE QUE L'API SPRING BOOT INTERROGERA
-- ============================================================================
CREATE OR REPLACE VIEW vw_ca_dashboard AS
SELECT
    t.Date_trs,
    YEAR(t.Date_trs)   AS annee,
    MONTH(t.Date_trs)  AS mois,
    DAY(t.Date_trs)    AS jour,

    t.Shop_id,
    COALESCE(d.nom, 'Agence non identifiée')        AS agence_nom,
    COALESCE(d.type_agence, 'Non renseigné')         AS type_agence,
    COALESCE(d.Ville, 'Non renseignée')              AS ville,
    COALESCE(d.region, 'Non renseignée')             AS region,
    d.type_source,

    t.Company_ID,
    t.Company_Name,

    t.Product                                          AS produit_source,
    COALESCE(p.product_normalise, t.Product)           AS produit,
    COALESCE(p.famille_produit, 'Non classé')          AS famille_produit,
    t.Product_Type,

    t.source_base,

    -- Chiffre d'affaires
    t.CMS_MAD                AS ca_ttc,
    t.CMS_MAD_HT             AS ca_ht,

    -- Commission
    t.CMS_TOTAL_Ratt_AP      AS commission_ttc,
    t.CMS_TOTAL_Ratt_AP_HT   AS commission_ht,

    -- Reste (déjà calculé dans vw_transactions_globales)
    t.reste_ttc,
    t.reste_ht,

    t.Amount_Mad,
    t.Reference_ID

FROM vw_transactions_globales t
LEFT JOIN vw_dim_agence d          ON t.Shop_id = d.point_vente_id
LEFT JOIN ref_product_mapping p    ON t.Product = p.product_source;


-- ============================================================================
-- 5. INDEX RECOMMANDÉS (performance — vu le volume, ~1,7 M lignes/mois)
-- ============================================================================
-- Les vues elles-mêmes ne portent pas d'index ; ce sont les TABLES sources
-- qui doivent être indexées pour que les vues restent rapides.

CREATE INDEX IF NOT EXISTS idx_dp_date       ON commission_table_dp(Date_trs);
CREATE INDEX IF NOT EXISTS idx_dp_shop       ON commission_table_dp(Shop_id);
CREATE INDEX IF NOT EXISTS idx_dp_product    ON commission_table_dp(Product);

CREATE INDEX IF NOT EXISTS idx_cm_date       ON commission_table(Date_trs);
CREATE INDEX IF NOT EXISTS idx_cm_shop       ON commission_table(Shop_id);
CREATE INDEX IF NOT EXISTS idx_cm_product    ON commission_table(Product);

CREATE INDEX IF NOT EXISTS idx_agencies_shop    ON agencies(Shop_ID);
CREATE INDEX IF NOT EXISTS idx_agencies_dp      ON agencies(Identifiant_DP);
CREATE INDEX IF NOT EXISTS idx_agencies_region  ON agencies(Region_Name);

-- Remarque : selon ta version MySQL, "CREATE INDEX IF NOT EXISTS" peut ne
-- pas être supporté (disponible à partir de MySQL 8.0.29). Si erreur de
-- syntaxe, retire "IF NOT EXISTS" et vérifie manuellement l'absence
-- préalable de l'index avant de le créer.


-- ============================================================================
-- 6. REQUÊTES DE VALIDATION RAPIDE
-- ============================================================================

-- Vérifier que la vue finale renvoie bien des données cohérentes
SELECT * FROM vw_ca_dashboard LIMIT 20;

-- CA global du mois en cours (test rapide d'un KPI)
SELECT
    SUM(ca_ttc) AS ca_total_ttc,
    SUM(ca_ht)  AS ca_total_ht,
    SUM(commission_ttc) AS commission_totale_ttc,
    SUM(reste_ttc)      AS reste_total_ttc,
    COUNT(DISTINCT Reference_ID) AS nb_transactions
FROM vw_ca_dashboard
WHERE annee = 2026 AND mois = 1;
