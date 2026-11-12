CREATE TABLE user_app_config (
  user_id UUID PRIMARY KEY REFERENCES auth.users (id) ON DELETE CASCADE,
  ads_disabled BOOLEAN NOT NULL DEFAULT false
);

ALTER TABLE user_app_config ENABLE ROW LEVEL SECURITY;

-- Read-only from the client: a row is only ever written by an admin (dashboard/service role),
-- so a user can see their own override but never grant it to themselves.
CREATE POLICY "users read own config" ON user_app_config FOR SELECT USING (auth.uid () = user_id);

ALTER PUBLICATION supabase_realtime ADD TABLE public.user_app_config;
