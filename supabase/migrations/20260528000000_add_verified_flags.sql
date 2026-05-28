-- Per-tile: did the AI check pass for this photo?
ALTER TABLE public."CompletedTiles" ADD COLUMN verified boolean NOT NULL DEFAULT false;

-- Per-card: are all bingo-winning tiles verified?
ALTER TABLE public."Card" ADD COLUMN verified boolean NOT NULL DEFAULT false;

-- Refresh card_progress to include card-level verified.
-- Must drop and recreate because CREATE OR REPLACE VIEW cannot insert a column
-- in the middle of an existing column list.
DROP VIEW IF EXISTS public.card_progress;

CREATE VIEW public.card_progress AS
SELECT
    c.id,
    c.user_id,
    c.created_at,
    c.completed,
    c.game_theme_id,
    c.verified,
    ROUND(
        (COUNT(ct.card_id) FILTER (WHERE ct.tile_index != 12)::numeric / 24.0 * 100),
        1
    ) AS percentage_completion
FROM public."Card" c
LEFT JOIN public."CompletedTiles" ct ON ct.card_id = c.id
GROUP BY c.id, c.user_id, c.created_at, c.completed, c.verified, c.game_theme_id;

GRANT SELECT ON public.card_progress TO anon, authenticated;
