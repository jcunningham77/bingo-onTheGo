-- Replace the old all-tiles-complete bingo check with proper 5-in-a-row detection.
-- Covers all 12 winning lines of a 5x5 grid (5 rows, 5 cols, 2 diagonals).
-- Tile indices are 0-based: row 1 = [0..4], row 2 = [5..9], ..., row 5 = [20..24].
-- The center free space (index 12) is always in CompletedTiles, so diagonals through
-- the center only require 4 user taps.

CREATE OR REPLACE FUNCTION public.check_bingo()
RETURNS TRIGGER AS $$
DECLARE
  completed_set INTEGER[];
  has_bingo BOOLEAN;
  target_card_id INTEGER;
BEGIN
  target_card_id := COALESCE(NEW.card_id, OLD.card_id);

  SELECT array_agg(tile_index) INTO completed_set
  FROM "CompletedTiles"
  WHERE card_id = target_card_id;

  has_bingo := (
    completed_set @> ARRAY[0,1,2,3,4]     OR  -- row 1
    completed_set @> ARRAY[5,6,7,8,9]     OR  -- row 2
    completed_set @> ARRAY[10,11,12,13,14] OR  -- row 3
    completed_set @> ARRAY[15,16,17,18,19] OR  -- row 4
    completed_set @> ARRAY[20,21,22,23,24] OR  -- row 5
    completed_set @> ARRAY[0,5,10,15,20]  OR  -- col 1
    completed_set @> ARRAY[1,6,11,16,21]  OR  -- col 2
    completed_set @> ARRAY[2,7,12,17,22]  OR  -- col 3
    completed_set @> ARRAY[3,8,13,18,23]  OR  -- col 4
    completed_set @> ARRAY[4,9,14,19,24]  OR  -- col 5
    completed_set @> ARRAY[0,6,12,18,24]  OR  -- diagonal TL→BR
    completed_set @> ARRAY[4,8,12,16,20]       -- diagonal TR→BL
  );

  UPDATE "Card"
  SET completed = COALESCE(has_bingo, FALSE)
  WHERE id = target_card_id;

  RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS trg_check_bingo_insert ON "CompletedTiles";
CREATE TRIGGER trg_check_bingo_insert
  AFTER INSERT ON "CompletedTiles"
  FOR EACH ROW EXECUTE FUNCTION public.check_bingo();

DROP TRIGGER IF EXISTS trg_check_bingo_delete ON "CompletedTiles";
CREATE TRIGGER trg_check_bingo_delete
  AFTER DELETE ON "CompletedTiles"
  FOR EACH ROW EXECUTE FUNCTION public.check_bingo();
