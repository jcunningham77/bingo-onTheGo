/**
 * moderate-tile-photo
 *
 * Triggered by a Database Webhook on storage.objects INSERT.
 * Runs two async checks on every tile proof photo:
 *   1. Hive Moderation — NSFW / explicit content gate
 *   2. Claude Haiku vision — verifies the photo matches the tile name
 *
 * Required Edge Function secrets (set via `supabase secrets set`):
 *   SUPABASE_URL            — project URL (auto-injected)
 *   SUPABASE_SERVICE_ROLE_KEY — service role key (auto-injected)
 *   HIVE_API_KEY            — Hive Moderation V3 API key
 *   ANTHROPIC_API_KEY       — Anthropic API key for Claude Haiku
 *
 * Database Webhook setup (Supabase dashboard → Database → Webhooks):
 *   Table:  storage.objects
 *   Event:  INSERT
 *   URL:    <project-edge-function-url>/moderate-tile-photo
 *
 * The webhook fires twice per upload (Supabase phantom-row behaviour).
 * We guard against the phantom by checking `record.metadata !== null`.
 */

import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const SUPABASE_URL = Deno.env.get("SUPABASE_URL")!;
const SUPABASE_SERVICE_ROLE_KEY = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
const HIVE_API_KEY = Deno.env.get("HIVE_API_KEY")!;
const ANTHROPIC_API_KEY = Deno.env.get("ANTHROPIC_API_KEY")!;

const TILE_PHOTO_PATH_PREFIX = "tiles/";
const TILE_PHOTO_BUCKET = "bingo-media";

// Hive NSFW probability threshold — images scoring above this are rejected.
const NSFW_REJECT_THRESHOLD = 0.7;

// Claude Haiku confidence threshold — images scoring above this are "verified".
const OBJECT_MATCH_THRESHOLD = 0.6;

const supabase = createClient(SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY);

Deno.serve(async (req: Request) => {
  try {
    const payload = await req.json();
    const record = payload?.record;

    // Filter: real rows only (guard against Supabase phantom-row double-insert)
    if (!record?.metadata) {
      return new Response("skipped: phantom row", { status: 200 });
    }

    // Filter: only process tile proof photos in the correct bucket
    if (
      record.bucket_id !== TILE_PHOTO_BUCKET ||
      !String(record.name ?? "").startsWith(TILE_PHOTO_PATH_PREFIX)
    ) {
      return new Response("skipped: not a tile photo", { status: 200 });
    }

    const storagePath: string = record.name;

    // Look up the media row by storage_path to get its id and check status
    const { data: mediaRow, error: mediaLookupError } = await supabase
      .from("media")
      .select("id, status")
      .eq("storage_path", storagePath)
      .maybeSingle();

    if (mediaLookupError || !mediaRow) {
      console.error("media row not found for path:", storagePath, mediaLookupError);
      return new Response("media row not found", { status: 200 });
    }

    // Idempotency guard — skip if already processed
    if (mediaRow.status !== "pending") {
      return new Response("skipped: already processed", { status: 200 });
    }

    // Generate a short-lived signed URL so external APIs can fetch the image
    const { data: signedUrlData, error: signedUrlError } = await supabase.storage
      .from(TILE_PHOTO_BUCKET)
      .createSignedUrl(storagePath, 120);

    if (signedUrlError || !signedUrlData?.signedUrl) {
      console.error("failed to create signed URL:", signedUrlError);
      return new Response("signed URL error", { status: 500 });
    }

    const imageUrl = signedUrlData.signedUrl;

    // ── Step 1: Hive Moderation ──────────────────────────────────────────────
    const nsfwResult = await runHiveModeration(imageUrl);

    if (nsfwResult === null) {
      // Hive call failed — fail open: mark approved so the user isn't blocked
      await setMediaStatus(mediaRow.id, "approved");
      console.warn("Hive moderation failed; failing open for media id:", mediaRow.id);
      return new Response("hive error; failed open", { status: 200 });
    }

    if (nsfwResult.isNsfw) {
      await setMediaStatus(mediaRow.id, "rejected_nsfw");
      // Delete the storage object so the content is not publicly accessible
      await supabase.storage.from(TILE_PHOTO_BUCKET).remove([storagePath]);
      console.log("rejected NSFW media id:", mediaRow.id, "score:", nsfwResult.score);
      return new Response("rejected_nsfw", { status: 200 });
    }

    // ── Step 2: Claude Haiku object verification ─────────────────────────────
    const tileName = await getTileName(mediaRow.id);

    if (!tileName) {
      // No tile association yet or tile name lookup failed — mark approved and move on
      await setMediaStatus(mediaRow.id, "approved");
      return new Response("approved (no tile association)", { status: 200 });
    }

    const verifyResult = await runClaudeVerification(imageUrl, tileName);

    if (verifyResult === null) {
      // Claude call failed — fail open
      await setMediaStatus(mediaRow.id, "approved");
      console.warn("Claude verification failed; failing open for media id:", mediaRow.id);
      return new Response("claude error; failed open", { status: 200 });
    }

    const finalStatus = verifyResult.match && verifyResult.confidence >= OBJECT_MATCH_THRESHOLD
      ? "verified"
      : "unverified";

    await setMediaStatus(mediaRow.id, finalStatus);
    console.log("media id:", mediaRow.id, "→", finalStatus, "reason:", verifyResult.reason);

    return new Response(finalStatus, { status: 200 });
  } catch (err) {
    console.error("unexpected error:", err);
    return new Response("internal error", { status: 500 });
  }
});

// ── Helpers ──────────────────────────────────────────────────────────────────

async function setMediaStatus(mediaId: number, status: string): Promise<void> {
  const { error } = await supabase.from("media").update({ status }).eq("id", mediaId);
  if (error) console.error("failed to update media status:", error);
}

/**
 * Looks up the tile name for the given media id by joining through CompletedTiles
 * and CardTiles.  Returns null if the media isn't attached to a tile yet.
 */
async function getTileName(mediaId: number): Promise<string | null> {
  // TODO: join CompletedTiles → Card → CardTiles to get tile_name for this media_id.
  // The join path is:
  //   CompletedTiles.media_id = mediaId → CompletedTiles.(card_id, tile_index)
  //   Card.id = card_id → Card.game_theme_id
  //   CardTiles.game_theme_id + position (tile_index) → tile_name
  //
  // Example query (adjust table/column names to match schema):
  //   const { data } = await supabase
  //     .from("CompletedTiles")
  //     .select("tile_index, Card(game_theme_id)")
  //     .eq("media_id", mediaId)
  //     .maybeSingle();
  //   if (!data) return null;
  //   const tiles = await supabase
  //     .from("CardTiles")
  //     .select("tile_name")
  //     .eq("game_theme_id", data.Card.game_theme_id)
  //     .order("id")   // assumes tiles are ordered consistently
  //     .range(data.tile_index, data.tile_index)
  //     .maybeSingle();
  //   return tiles.data?.tile_name ?? null;
  return null; // TODO: implement above
}

interface HiveModerationResult {
  isNsfw: boolean;
  score: number;
}

/**
 * Calls the Hive Moderation V3 API.
 * Returns null on network / parse failure (caller should fail open).
 *
 * TODO: Replace stub with real Hive API call once HIVE_API_KEY is provisioned.
 * Docs: https://docs.thehive.ai/docs/visual-content-moderation
 *
 * Example implementation:
 *   const resp = await fetch("https://api.thehive.ai/api/v2/task/sync", {
 *     method: "POST",
 *     headers: { "Authorization": `token ${HIVE_API_KEY}`, "Content-Type": "application/json" },
 *     body: JSON.stringify({ url: imageUrl }),
 *   });
 *   const json = await resp.json();
 *   const classes = json?.status?.[0]?.response?.output?.[0]?.classes ?? [];
 *   const nsfwScore = classes.find((c: any) => c.class === "general_nsfw")?.score ?? 0;
 *   return { isNsfw: nsfwScore >= NSFW_REJECT_THRESHOLD, score: nsfwScore };
 */
async function runHiveModeration(_imageUrl: string): Promise<HiveModerationResult | null> {
  // TODO: implement Hive API call (see JSDoc above)
  console.log("Hive moderation: stub — treating all images as safe");
  return { isNsfw: false, score: 0 };
}

interface ClaudeVerificationResult {
  match: boolean;
  confidence: number;
  reason: string;
}

/**
 * Calls Claude Haiku vision to verify the image contains the named tile object.
 * Returns null on network / parse failure (caller should fail open).
 *
 * TODO: Replace stub with real Anthropic API call once ANTHROPIC_API_KEY is provisioned.
 * Docs: https://docs.anthropic.com/en/api/messages
 *
 * Example implementation:
 *   const resp = await fetch("https://api.anthropic.com/v1/messages", {
 *     method: "POST",
 *     headers: {
 *       "x-api-key": ANTHROPIC_API_KEY,
 *       "anthropic-version": "2023-06-01",
 *       "content-type": "application/json",
 *     },
 *     body: JSON.stringify({
 *       model: "claude-haiku-4-5-20251001",
 *       max_tokens: 256,
 *       system: `You are a content verification assistant for a bingo game app.
 *                A user uploaded a photo to prove they spotted something for a bingo tile.
 *                Respond ONLY with valid JSON: {"match": true/false, "confidence": 0.0-1.0, "reason": "..."}`,
 *       messages: [{
 *         role: "user",
 *         content: [
 *           { type: "image", source: { type: "url", url: imageUrl } },
 *           { type: "text", text: `The bingo tile is: "${tileName}". Does this photo show evidence of it? Be lenient — partial or indirect evidence counts.` },
 *         ],
 *       }],
 *     }),
 *   });
 *   const json = await resp.json();
 *   return JSON.parse(json.content[0].text);
 */
async function runClaudeVerification(
  _imageUrl: string,
  tileName: string,
): Promise<ClaudeVerificationResult | null> {
  // TODO: implement Anthropic API call (see JSDoc above)
  console.log("Claude verification: stub — marking all images as verified for tile:", tileName);
  return { match: true, confidence: 1.0, reason: "stub: not yet implemented" };
}
