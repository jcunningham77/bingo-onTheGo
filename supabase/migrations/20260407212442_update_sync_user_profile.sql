-- Update sync_user_profile to respect custom_avatar_url priority.
--
-- Priority order for public.profiles.avatar_url:
--   1. user_metadata.custom_avatar_url  — set by the client when the user uploads a custom avatar;
--      stored in auth.users.raw_user_meta_data and never overwritten by OAuth providers.
--   2. user_metadata.avatar_url         — supplied by the OAuth provider on each login; used only
--      to bootstrap a profile that has no avatar yet (avatar_url IS NULL).
--   3. Existing value                   — preserved if neither of the above applies.
--
-- This prevents a fresh OAuth login from stomping a previously uploaded avatar.

CREATE OR REPLACE FUNCTION public.sync_user_profile()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
begin
  insert into public.profiles (id, username, avatar_url)
  values (
    new.id,
    new.raw_user_meta_data ->> 'name',
    coalesce(
      new.raw_user_meta_data ->> 'custom_avatar_url',  -- uploaded avatar (highest priority)
      new.raw_user_meta_data ->> 'avatar_url'           -- OAuth avatar as fallback for new rows
    )
  )
  on conflict (id) do update
  set
    username = excluded.username,
    avatar_url = coalesce(
      new.raw_user_meta_data ->> 'custom_avatar_url',  -- uploaded: always wins when set
      case
        when profiles.avatar_url is null               -- no avatar yet: bootstrap from OAuth
          then new.raw_user_meta_data ->> 'avatar_url'
        else profiles.avatar_url                       -- already has avatar: preserve it
      end
    ),
    updated_at = now();

  return new;
end;
$$;
