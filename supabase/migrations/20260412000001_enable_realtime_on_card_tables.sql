-- Enable Supabase Realtime for the tables that drive leaderboard_summary.
-- This adds them to the supabase_realtime logical replication publication so
-- that WebSocket subscribers receive Postgres Changes events.
ALTER PUBLICATION supabase_realtime ADD TABLE public."Card";
ALTER PUBLICATION supabase_realtime ADD TABLE public."CompletedTiles";
