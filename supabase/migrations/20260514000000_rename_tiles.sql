-- Rename CardTiles for clarity:
-- * Remove leading articles (A, An, The)
-- * Shorten verbose names
-- * Split compound single words (sandcastle, paddleboard, cheesesteak)
-- * Apply user-specified renames (XL Stuffed Animal, Lemonade, etc.)
-- IMPORTANT: Verify game_theme_id values match your Supabase project
--   before running (1=Carnival, 2=Beach, 3=Happy Hour, 4=Boardwalk, 5=Food Festival).

-- ── Theme 1: Carnival ────────────────────────────────────────────
UPDATE "CardTiles" SET tile_name = 'XL Stuffed Animal'  WHERE game_theme_id = 1 AND tile_name = 'Very large stuffed animal';
UPDATE "CardTiles" SET tile_name = 'Clown'              WHERE game_theme_id = 1 AND tile_name = 'A clown';
UPDATE "CardTiles" SET tile_name = 'Shooting Game'      WHERE game_theme_id = 1 AND tile_name = 'A shooting game';
UPDATE "CardTiles" SET tile_name = 'Slushie'            WHERE game_theme_id = 1 AND tile_name = 'A slushie';
UPDATE "CardTiles" SET tile_name = 'Fruity Beverage'    WHERE game_theme_id = 1 AND tile_name = 'A fruity beverage';
UPDATE "CardTiles" SET tile_name = 'Political T-Shirt'  WHERE game_theme_id = 1 AND tile_name = 'A political t-shirt';

-- ── Theme 2: Beach ───────────────────────────────────────────────
UPDATE "CardTiles" SET tile_name = 'Lemonade'           WHERE game_theme_id = 2 AND tile_name = 'Ice cold lemonade';
UPDATE "CardTiles" SET tile_name = 'Sunburn'            WHERE game_theme_id = 2 AND tile_name = 'Someone with a sunburn';
UPDATE "CardTiles" SET tile_name = 'Socks w/ Sandals'   WHERE game_theme_id = 2 AND tile_name = 'Socks with sandals';
UPDATE "CardTiles" SET tile_name = 'Pizza'              WHERE game_theme_id = 2 AND tile_name = 'A pizza';
UPDATE "CardTiles" SET tile_name = 'Red Cooler'         WHERE game_theme_id = 2 AND tile_name = 'A red cooler';
UPDATE "CardTiles" SET tile_name = 'Wagon'              WHERE game_theme_id = 2 AND tile_name = 'A wagon';
UPDATE "CardTiles" SET tile_name = 'Yellow Umbrella'    WHERE game_theme_id = 2 AND tile_name = 'A yellow umbrella';
UPDATE "CardTiles" SET tile_name = 'Crab'               WHERE game_theme_id = 2 AND tile_name = 'A crab';
UPDATE "CardTiles" SET tile_name = 'Raft'               WHERE game_theme_id = 2 AND tile_name = 'A raft';
UPDATE "CardTiles" SET tile_name = 'Baby Stroller'      WHERE game_theme_id = 2 AND tile_name = 'A baby stroller';
UPDATE "CardTiles" SET tile_name = 'Tent'               WHERE game_theme_id = 2 AND tile_name = 'A tent';
UPDATE "CardTiles" SET tile_name = 'Sand Castle'        WHERE game_theme_id = 2 AND tile_name = 'Sandcastle';
UPDATE "CardTiles" SET tile_name = 'Paddle Board'       WHERE game_theme_id = 2 AND tile_name = 'Paddleboard';

-- ── Theme 3: Happy Hour ──────────────────────────────────────────
UPDATE "CardTiles" SET tile_name = 'Fancy Watch'        WHERE game_theme_id = 3 AND tile_name = 'Expensive wrist watch';
UPDATE "CardTiles" SET tile_name = 'Loose Necktie'      WHERE game_theme_id = 3 AND tile_name = 'Loosened neck tie';

-- ── Theme 4: Boardwalk ───────────────────────────────────────────
UPDATE "CardTiles" SET tile_name = 'Shooting Game'      WHERE game_theme_id = 4 AND tile_name = 'A shooting game';
UPDATE "CardTiles" SET tile_name = 'Political T-Shirt'  WHERE game_theme_id = 4 AND tile_name = 'A political t-shirt';
UPDATE "CardTiles" SET tile_name = 'Sunburn'            WHERE game_theme_id = 4 AND tile_name = 'Someone with a sunburn';
UPDATE "CardTiles" SET tile_name = 'Socks w/ Sandals'   WHERE game_theme_id = 4 AND tile_name = 'Socks with sandals';
UPDATE "CardTiles" SET tile_name = 'Shark Merch'        WHERE game_theme_id = 4 AND tile_name = 'Something with a shark on it';
UPDATE "CardTiles" SET tile_name = 'Retro Car'          WHERE game_theme_id = 4 AND tile_name = 'A retro car';
UPDATE "CardTiles" SET tile_name = 'Dog'                WHERE game_theme_id = 4 AND tile_name = 'A dog';
UPDATE "CardTiles" SET tile_name = 'Cat'                WHERE game_theme_id = 4 AND tile_name = 'A cat';
UPDATE "CardTiles" SET tile_name = 'Hermit Crab'        WHERE game_theme_id = 4 AND tile_name = 'A hermit crab';

-- ── Theme 5: Food Festival ───────────────────────────────────────
UPDATE "CardTiles" SET tile_name = 'Foamy Drink'        WHERE game_theme_id = 5 AND tile_name = 'Drink with foam';
UPDATE "CardTiles" SET tile_name = 'Al Fresco'          WHERE game_theme_id = 5 AND tile_name = 'Al fresco dining';
UPDATE "CardTiles" SET tile_name = 'Cheese Steak'       WHERE game_theme_id = 5 AND tile_name = 'Cheesesteak';
