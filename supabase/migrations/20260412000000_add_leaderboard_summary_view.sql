CREATE OR REPLACE VIEW public.leaderboard_summary AS
SELECT
    p.id                                                    AS user_id,
    p.username,
    p.avatar_url,
    COUNT(c.id)                                             AS card_count,
    COUNT(c.id) FILTER (WHERE c.completed = true)           AS completed_card_count,
    ROUND(
        AVG(COALESCE(tile_counts.completed_tile_count, 0) / 9.0 * 100)::numeric,
        1
    )                                                       AS avg_progress_percent
FROM public.profiles p
JOIN public."Card" c
    ON c.user_id = p.id
    AND c.created_at >= NOW() - INTERVAL '30 days'
LEFT JOIN (
    SELECT card_id, COUNT(*) AS completed_tile_count
    FROM public."CompletedTiles"
    GROUP BY card_id
) AS tile_counts ON tile_counts.card_id = c.id
GROUP BY p.id, p.username, p.avatar_url
ORDER BY card_count DESC, completed_card_count DESC;
