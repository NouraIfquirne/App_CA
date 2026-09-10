export function levenshtein(a, b) {
  const m = a.length;
  const n = b.length;
  const dp = Array.from({ length: m + 1 }, () => new Array(n + 1).fill(0));

  for (let i = 0; i <= m; i++) dp[i][0] = i;
  for (let j = 0; j <= n; j++) dp[0][j] = j;

  for (let i = 1; i <= m; i++) {
    for (let j = 1; j <= n; j++) {
      const cost = a[i - 1] === b[j - 1] ? 0 : 1;
      dp[i][j] = Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost);
    }
  }

  return dp[m][n];
}

export function fuzzyScore(query, target) {
  const q = query.trim().toLowerCase();
  const t = String(target).toLowerCase();

  if (!q) return 0;

  if (t.startsWith(q)) return 1000 - q.length;
  if (t.includes(q)) return 800 - q.length;

  let best = Infinity;
  const words = t.split(/\s+/);

  for (const w of words) {
    best = Math.min(best, levenshtein(q, w));
  }

  best = Math.min(best, levenshtein(q, t.slice(0, q.length)));

  const maxAllowed = Math.max(1, Math.floor(q.length * 0.4));
  if (best > maxAllowed) return -1;

  return 500 - best * 10;
}

export function filtrerOptionsFuzzy(options, query) {
  if (!query.trim()) return options || [];

  return (options || [])
    .map((item) => ({ item, score: fuzzyScore(query, item) }))
    .filter((r) => r.score >= 0)
    .sort((a, b) => b.score - a.score)
    .map((r) => r.item);
}
