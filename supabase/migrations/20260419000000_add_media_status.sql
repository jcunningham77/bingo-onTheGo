-- Track moderation state for uploaded media.
-- pending   = just uploaded, moderation not yet run
-- approved  = passed NSFW check; AI verification not yet run (or skipped)
-- rejected_nsfw = failed NSFW check; storage object should be deleted by Edge Function
-- verified  = passed both NSFW and AI object-match check
-- unverified = passed NSFW but AI could not confirm the named object (kept, soft warning)
ALTER TABLE media
    ADD COLUMN status TEXT NOT NULL DEFAULT 'pending'
        CHECK (status IN ('pending', 'approved', 'rejected_nsfw', 'verified', 'unverified'));
