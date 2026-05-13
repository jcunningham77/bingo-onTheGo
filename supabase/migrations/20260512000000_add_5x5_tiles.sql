-- Add 16 new CardTiles per theme to expand from 9-tile (3x3) to 25-tile (5x5) bingo cards.
-- Theme IDs assumed: 1=Carnival, 2=Beach, 3=Happy Hour, 4=Boardwalk, 5=Food Festival
-- IMPORTANT: Verify theme IDs in Supabase Studio before running.

-- Theme 1 — Carnival (new tiles)
INSERT INTO "CardTiles" (game_theme_id, tile_name) VALUES
  (1, 'Very large stuffed animal'),
  (1, 'Duct tape'),
  (1, 'Swings'),
  (1, 'A clown'),
  (1, 'A shooting game'),
  (1, 'Funnel cake'),
  (1, 'Fried Oreos'),
  (1, 'Hot dog vendor'),
  (1, 'French fry stand'),
  (1, 'A slushie'),
  (1, 'A fruity beverage'),
  (1, 'A political t-shirt'),
  (1, 'Tilt-a-whirl'),
  (1, 'Face painting'),
  (1, 'Goldfish bowl'),
  (1, 'Corn dog');

-- Theme 2 — Beach (new tiles)
INSERT INTO "CardTiles" (game_theme_id, tile_name) VALUES
  (2, 'Someone with a sunburn'),
  (2, 'Socks with sandals'),
  (2, 'Alcohol'),
  (2, 'Watermelon'),
  (2, 'A pizza'),
  (2, 'A red cooler'),
  (2, 'A wagon'),
  (2, 'A yellow umbrella'),
  (2, 'Seaweed'),
  (2, 'Jellyfish'),
  (2, 'A crab'),
  (2, 'A raft'),
  (2, 'A baby stroller'),
  (2, 'A tent'),
  (2, 'Broken sunglasses'),
  (2, 'Paddleboard');

-- Theme 3 — Happy Hour (new tiles)
INSERT INTO "CardTiles" (game_theme_id, tile_name) VALUES
  (3, 'Wine flight'),
  (3, 'Matches'),
  (3, 'Pitcher of beer'),
  (3, 'Bar snacks'),
  (3, 'Pitcher of margaritas'),
  (3, 'Champagne'),
  (3, 'Shots'),
  (3, 'Business casual'),
  (3, 'Suit and tie'),
  (3, 'Briefcase'),
  (3, 'Expensive wrist watch'),
  (3, 'Loosened neck tie'),
  (3, 'High heels'),
  (3, 'Broken glass'),
  (3, 'Happy hour sign'),
  (3, 'Tip jar');

-- Theme 4 — Boardwalk (new tiles)
INSERT INTO "CardTiles" (game_theme_id, tile_name) VALUES
  (4, 'XL stuffed animal'),
  (4, 'A shooting game'),
  (4, 'Pizza slice'),
  (4, 'Ice cream cone'),
  (4, 'Boardwalk fries'),
  (4, 'Something with a shark on it'),
  (4, 'Mini-golf'),
  (4, 'A retro car'),
  (4, 'Tandem bike'),
  (4, 'A political t-shirt'),
  (4, 'Someone with a sunburn'),
  (4, 'Socks with sandals'),
  (4, 'A dog'),
  (4, 'A cat'),
  (4, 'A hermit crab'),
  (4, 'Ring toss');

-- Theme 5 — Food Festival (new tiles)
INSERT INTO "CardTiles" (game_theme_id, tile_name) VALUES
  (5, 'Wine flight'),
  (5, 'Truffle oil'),
  (5, 'Drink with foam'),
  (5, 'Seasonal menu'),
  (5, 'Happy hour bites'),
  (5, 'Prix fixe menu'),
  (5, 'Chef''s table'),
  (5, 'Al fresco dining'),
  (5, 'Cheesesteak'),
  (5, 'Matches'),
  (5, 'Brick oven'),
  (5, 'White tablecloth'),
  (5, 'Chalkboard menu'),
  (5, 'Sourdough bread'),
  (5, 'Oysters'),
  (5, 'Craft cocktail');
