CREATE TABLE app_config (
  id INTEGER PRIMARY KEY DEFAULT 1,
  show_tile_icons BOOLEAN NOT NULL DEFAULT false,
  require_photo_to_complete_tile BOOLEAN NOT NULL DEFAULT false,
  CONSTRAINT single_row CHECK (id = 1)
);

INSERT INTO app_config (id) VALUES (1);

ALTER TABLE app_config ENABLE ROW LEVEL SECURITY;
CREATE POLICY "anon read" ON app_config FOR SELECT USING (true);
