-- CompletedTiles: allow any authenticated user to read completed tile rows.
-- The existing owner-only SELECT policy (if present) uses PERMISSIVE mode, so
-- adding this policy means the effective rule becomes:
--   owner-only OR authenticated → authenticated users can see all completed tiles.
-- Write policies (INSERT/UPDATE/DELETE) are unaffected.
CREATE POLICY "authenticated users can read completed tiles"
    ON public."CompletedTiles"
    FOR SELECT
    TO authenticated
    USING (true);

-- media: allow any authenticated user to read media rows so that the
-- PostgREST embedded join (media(public_url)) resolves correctly when
-- another user views a card they don't own.
CREATE POLICY "authenticated users can read media"
    ON public.media
    FOR SELECT
    TO authenticated
    USING (true);
