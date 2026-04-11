-- Make public.profiles.username non-null with a robust fallback chain.
--
-- Username resolution priority (in sync_user_profile trigger):
--   1. raw_user_meta_data.full_name  — Google, Facebook, Apple (first login only)
--   2. raw_user_meta_data.fullname   — alternate OAuth field name
--   3. raw_user_meta_data.nickname   — GitHub and some OIDC providers
--   4. prefix of raw_user_meta_data.email before '@'
--   5. random entry from public.silly_names  — Apple with no name/email shared
--      (stored with default_username = true so the app can prompt the user to set a real name)
--
-- Step ordering is strict:
--   ADD COLUMN → CREATE silly_names → CREATE helper fn → BACKFILL → SET NOT NULL → new trigger
-- The backfill (step 4) must complete before the NOT NULL constraint (step 5) is applied.


-- ---------------------------------------------------------------------------
-- Step 1: Add default_username flag
-- ---------------------------------------------------------------------------
ALTER TABLE public.profiles
    ADD COLUMN IF NOT EXISTS default_username BOOLEAN NOT NULL DEFAULT FALSE;


-- ---------------------------------------------------------------------------
-- Step 2: Silly names lookup table
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.silly_names (
    id   SERIAL PRIMARY KEY,
    name TEXT   NOT NULL UNIQUE
);

INSERT INTO public.silly_names (name) VALUES
    ('brave-otter'),
    ('clever-panda'),
    ('fuzzy-koala'),
    ('jolly-lemur'),
    ('swift-falcon'),
    ('zesty-quokka'),
    ('bold-narwhal'),
    ('lucky-ferret'),
    ('merry-iguana'),
    ('peppy-marmot'),
    ('goofy-walrus'),
    ('witty-toucan'),
    ('bouncy-gecko'),
    ('spunky-llama'),
    ('dapper-stoat'),
    ('quirky-bison'),
    ('lively-vixen'),
    ('sassy-badger'),
    ('nifty-condor'),
    ('plucky-dingo'),
    ('cheery-moose'),
    ('fancy-possum'),
    ('zippy-wombat'),
    ('noble-jaguar'),
    ('frisky-lynx'),
    ('cheeky-tapir'),
    ('perky-oriole'),
    ('snazzy-puffin'),
    ('dandy-ocelot'),
    ('chipper-kiwi'),
    ('groovy-capybara'),
    ('stellar-marmot'),
    ('breezy-alpaca'),
    ('cosmic-meerkat'),
    ('funky-axolotl'),
    ('spiffy-manatee'),
    ('jazzy-platypus'),
    ('bubbly-echidna'),
    ('fleet-mongoose'),
    ('gleamy-kinkajou')
ON CONFLICT (name) DO NOTHING;


-- ---------------------------------------------------------------------------
-- Step 3: Helper function — pick a random silly name
-- ---------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.get_random_silly_name()
RETURNS text
LANGUAGE sql
STABLE
AS $$
    SELECT name
    FROM   public.silly_names
    ORDER  BY random()
    LIMIT  1;
$$;


-- ---------------------------------------------------------------------------
-- Step 4: Backfill existing NULL / blank usernames BEFORE enforcing NOT NULL
-- ---------------------------------------------------------------------------
UPDATE public.profiles
SET
    username         = public.get_random_silly_name(),
    default_username = true
WHERE username IS NULL
   OR TRIM(username) = '';


-- ---------------------------------------------------------------------------
-- Step 5: Enforce NOT NULL — safe now that zero NULLs remain
-- ---------------------------------------------------------------------------
ALTER TABLE public.profiles
    ALTER COLUMN username SET NOT NULL;


-- ---------------------------------------------------------------------------
-- Step 6: Replace sync_user_profile() with robust fallback logic
-- ---------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.sync_user_profile()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
DECLARE
    v_username         text;
    v_default_username boolean := false;
BEGIN
    -- Resolve username in priority order.
    -- NULLIF(TRIM(...), '') treats blank strings the same as NULL, which matters
    -- for providers that send "" rather than omitting the key entirely.
    v_username := COALESCE(
        NULLIF(TRIM(new.raw_user_meta_data ->> 'full_name'),  ''),  -- Google, Facebook, Apple (1st login)
        NULLIF(TRIM(new.raw_user_meta_data ->> 'fullname'),   ''),  -- alternate OAuth field name
        NULLIF(TRIM(new.raw_user_meta_data ->> 'nickname'),   ''),  -- GitHub / OIDC providers
        NULLIF(TRIM(SPLIT_PART(COALESCE(new.raw_user_meta_data ->> 'email', ''), '@', 1)), '')  -- email prefix
    );

    -- Last resort: Apple Sign-In with no name and no email shared.
    -- Mark the profile so the app can prompt the user to set a real username.
    IF v_username IS NULL THEN
        v_username         := public.get_random_silly_name();
        v_default_username := true;
    END IF;

    INSERT INTO public.profiles (id, username, default_username, avatar_url, updated_at)
    VALUES (
        new.id,
        v_username,
        v_default_username,
        COALESCE(
            new.raw_user_meta_data ->> 'custom_avatar_url',  -- uploaded avatar (highest priority)
            new.raw_user_meta_data ->> 'avatar_url'          -- OAuth avatar as fallback for new rows
        ),
        now()
    )
    ON CONFLICT (id) DO UPDATE
    SET
        -- Only replace username if the stored one is still a generated default
        -- AND we now have a real name available (e.g. Apple user revisits after
        -- initially sharing no info, or provider now supplies a name).
        username = CASE
            WHEN profiles.default_username = true AND v_default_username = false
                THEN v_username
            ELSE profiles.username
        END,

        default_username = CASE
            WHEN profiles.default_username = true AND v_default_username = false
                THEN false
            ELSE profiles.default_username
        END,

        -- Avatar priority: custom upload always wins; OAuth bootstraps only when
        -- no avatar exists yet; otherwise preserve the existing value.
        avatar_url = COALESCE(
            new.raw_user_meta_data ->> 'custom_avatar_url',
            CASE
                WHEN profiles.avatar_url IS NULL
                    THEN new.raw_user_meta_data ->> 'avatar_url'
                ELSE profiles.avatar_url
            END
        ),

        updated_at = now();

    RETURN new;
END;
$$;
