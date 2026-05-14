-- Exclude the free center space (tile_index = 12) from percentage completion.
-- There are 24 "real" tiles per card; the center is always completed and should
-- not inflate or count toward the player's progress.
CREATE OR REPLACE VIEW public.card_progress AS
SELECT
    c.id AS id,
    c.user_id,
    c.created_at,
    c.completed,
    c.game_theme_id,
    ROUND(
        (COUNT(ct.card_id) FILTER (WHERE ct.tile_index != 12)::numeric / 24.0 * 100),
        1
    ) AS percentage_completion
FROM public."Card" c
LEFT JOIN public."CompletedTiles" ct ON ct.card_id = c.id
GROUP BY c.id, c.user_id, c.created_at, c.completed, c.game_theme_id;

GRANT SELECT ON public.card_progress TO anon, authenticated;
