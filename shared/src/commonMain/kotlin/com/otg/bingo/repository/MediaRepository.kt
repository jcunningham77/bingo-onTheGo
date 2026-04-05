package com.otg.bingo.repository

import com.otg.bingo.model.MediaRecord

interface MediaRepository {
    /**
     * Uploads [bytes] to Supabase Storage, inserts a row in the `media` table,
     * and returns the resulting [MediaRecord] containing the public URL.
     * [pathPrefix] namespaces files, e.g. "avatars" or "tiles".
     */
    suspend fun uploadMedia(
        bytes: ByteArray,
        mimeType: String,
        pathPrefix: String,
    ): Result<MediaRecord>

    /**
     * Updates the `profiles` table to set profile_media_id = [mediaId].
     */
    suspend fun updateProfileMedia(mediaId: Long): Result<Unit>

    /**
     * Associates [mediaId] with the CompletedTiles row for [cardId] / [tileIndex].
     */
    suspend fun attachMediaToTile(
        cardId: Int,
        tileIndex: Int,
        mediaId: Long,
    ): Result<Unit>
}
