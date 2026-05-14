-- Update card_progress view: divide by 25 instead of 9 for the 5x5 grid.
CREATE OR REPLACE VIEW public.card_progress AS
SELECT
    c.id AS id,
    c.user_id,
    c.created_at,
    c.completed,
    c.game_theme_id,
    ROUND(
        (COUNT(ct.card_id)::numeric / 25.0 * 100),
        1
    ) AS percentage_completion
FROM public."Card" c
LEFT JOIN public."CompletedTiles" ct ON ct.card_id = c.id
GROUP BY c.id, c.user_id, c.created_at, c.completed, c.game_theme_id;

GRANT SELECT ON public.card_progress TO anon, authenticated;

-- Backfill center free space (tile_index = 12) for all existing cards
-- that don't already have it. This ensures old cards get the free space.
INSERT INTO "CompletedTiles" (card_id, tile_index)
SELECT c.id, 12
FROM "Card" c
WHERE c.id NOT IN (
    SELECT card_id FROM "CompletedTiles" WHERE tile_index = 12
)
ON CONFLICT DO NOTHING;
