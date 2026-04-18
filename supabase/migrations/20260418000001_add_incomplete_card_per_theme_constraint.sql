-- Prevent a user from having more than one incomplete card per game theme
CREATE UNIQUE INDEX unique_incomplete_card_per_user_theme
  ON "Card" (user_id, game_theme_id)
  WHERE completed = false;
