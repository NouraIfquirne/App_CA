-- Étale les transactions SIM2025_ sur les mois 1 à 8 de 2025 (graphiques temporelle / comparaison)
USE dc_data;

UPDATE t_ca_transactions t
INNER JOIN (
    SELECT
        reference_id,
        NTILE(8) OVER (ORDER BY id) AS bucket
    FROM t_ca_transactions
    WHERE reference_id LIKE 'SIM2025_%'
) rep ON rep.reference_id = t.reference_id
SET
    t.mois = rep.bucket,
    t.jour = 15,
    t.date_jour = STR_TO_DATE(CONCAT('2025-', LPAD(rep.bucket, 2, '0'), '-15'), '%Y-%m-%d');

-- Étaler ensuite sur tous les jours du mois (voir seed_spread_jours_2025.sql)

SELECT mois, COUNT(*) AS nb, ROUND(SUM(ca_ttc), 0) AS ca_ttc
FROM t_ca_transactions
WHERE annee = 2025 AND reference_id LIKE 'SIM2025_%'
GROUP BY mois
ORDER BY mois;

SELECT mois, COUNT(*) AS nb_total_2025
FROM t_ca_transactions
WHERE annee = 2025
GROUP BY mois
ORDER BY mois;
