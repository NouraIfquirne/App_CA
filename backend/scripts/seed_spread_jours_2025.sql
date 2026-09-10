-- Répartit les transactions SIM 2025 sur tous les jours de chaque mois
-- (corrige le pic unique visible dans Analyse temporelle)
USE dc_data;

UPDATE t_ca_transactions t
INNER JOIN (
    SELECT
        id,
        mois,
        NTILE(
            DAY(LAST_DAY(STR_TO_DATE(CONCAT('2025-', LPAD(mois, 2, '0'), '-01'), '%Y-%m-%d')))
        ) OVER (PARTITION BY mois ORDER BY id) AS jour_rep
    FROM t_ca_transactions
    WHERE annee = 2025
      AND (reference_id LIKE 'SIM2025_%' OR reference_id LIKE 'SIM25M%')
) rep ON rep.id = t.id
SET
    t.jour = rep.jour_rep,
    t.date_jour = STR_TO_DATE(
        CONCAT('2025-', LPAD(t.mois, 2, '0'), '-', LPAD(rep.jour_rep, 2, '0')),
        '%Y-%m-%d'
    );

-- Vérification : février 2025
SELECT jour, COUNT(*) AS nb, ROUND(SUM(ca_ttc), 0) AS ca_ttc
FROM t_ca_transactions
WHERE annee = 2025 AND mois = 2
GROUP BY jour
ORDER BY jour;

SELECT mois, COUNT(DISTINCT jour) AS jours_remplis, COUNT(*) AS nb
FROM t_ca_transactions
WHERE annee = 2025 AND reference_id LIKE 'SIM%'
GROUP BY mois
ORDER BY mois;
