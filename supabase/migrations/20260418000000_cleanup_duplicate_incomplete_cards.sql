-- Delete all incomplete cards except the most recent one per (user_id, game_theme_id)
DELETE FROM "Card"
WHERE id IN (
  SELECT id FROM (
    SELECT
      id,
      ROW_NUMBER() OVER (PARTITION BY user_id, game_theme_id ORDER BY created_at DESC) AS rn
    FROM "Card"
    WHERE completed = false
  ) ranked
  WHERE rn > 1
);
