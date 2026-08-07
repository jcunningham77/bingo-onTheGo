-- Rename CardTiles (round 2): shorten/reword for better tile-text wrapping.
-- Matches are case-insensitive since some prior renames landed with
-- inconsistent casing (see 20260514000000_rename_tiles.sql — the Lemonade
-- rename never matched its row due to a case mismatch).
-- IMPORTANT: Verify game_theme_id values match your Supabase project
--   before running (1=Carnival, 2=Beach, 3=Happy Hour, 4=Boardwalk, 5=Food Festival).

UPDATE "CardTiles" SET tile_name = 'Tilt a Whirl'         WHERE game_theme_id = 1 AND lower(tile_name) = lower('Tilt-a-whirl');
UPDATE "CardTiles" SET tile_name = 'Biz Casual'          WHERE game_theme_id = 3 AND lower(tile_name) = lower('Business casual');
UPDATE "CardTiles" SET tile_name = 'Pitcher of Margs'     WHERE game_theme_id = 3 AND lower(tile_name) = lower('Pitcher of margaritas');
UPDATE "CardTiles" SET tile_name = 'Salted Marg Glass'    WHERE game_theme_id = 3 AND lower(tile_name) = lower('Margarita Glass');
UPDATE "CardTiles" SET tile_name = 'Ice Cold Lemon Ade'   WHERE game_theme_id = 2 AND lower(tile_name) = lower('Ice Cold Lemonade');
UPDATE "CardTiles" SET tile_name = 'Arcade'               WHERE game_theme_id = 4 AND lower(tile_name) = lower('Boardwalk Arcade');
UPDATE "CardTiles" SET tile_name = 'Salt Water Taffy'     WHERE game_theme_id = 4 AND lower(tile_name) = lower('Saltwater Taffy');
UPDATE "CardTiles" SET tile_name = 'Mini Golf'            WHERE game_theme_id = 4 AND lower(tile_name) = lower('Mini-golf');
UPDATE "CardTiles" SET tile_name = 'Sour Dough Bread'     WHERE game_theme_id = 5 AND lower(tile_name) = lower('Sourdough Bread');
