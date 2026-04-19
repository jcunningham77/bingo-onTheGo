package com.otg.bingo.repository

import com.otg.bingo.model.MediaRecord
import com.otg.bingo.repository.internal.SUPABASE_HOST
import com.otg.bingo.repository.internal.isSuccess
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.ByteArrayContent
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Clock

private const val BUCKET = "bingo-media"

@Serializable
private data class MediaInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("storage_path") val storagePath: String,
    @SerialName("public_url") val publicUrl: String,
)

@Serializable
private data class ProfileMediaPatchDto(
    @SerialName("profile_media_id") val profileMediaId: Long,
)

@Serializable
private data class TileMediaPatchDto(
    @SerialName("media_id") val mediaId: Long,
)

class MediaRepositoryImpl(
    val httpClient: HttpClient,
    val authRepository: AuthRepository,
) : MediaRepository {
    override suspend fun uploadMedia(
        bytes: ByteArray,
        mimeType: String,
        pathPrefix: String,
    ): Result<MediaRecord> {
        val userProfile =
            authRepository.currentUser().first()
                ?: return Result.failure(Exception("No user logged in"))

        val timestamp = Clock.System.now().toEpochMilliseconds()
        val storagePath = "$pathPrefix/${userProfile.userId}/$timestamp.jpg"
        val publicUrl = "$SUPABASE_HOST/storage/v1/object/public/$BUCKET/$storagePath"

        val storageResponse =
            runCatching {
                httpClient.post("$SUPABASE_HOST/storage/v1/object/$BUCKET/$storagePath") {
                    timeout {
                        socketTimeoutMillis = 120_000
                        requestTimeoutMillis = 120_000
                    }
                    header("x-upsert", "true")
                    setBody(ByteArrayContent(bytes = bytes, contentType = ContentType.parse(mimeType)))
                }
            }.getOrElse { return Result.failure(it) }
        if (!storageResponse.isSuccess()) {
            return Result.failure(Exception("Storage upload failed: ${storageResponse.status}"))
        }

        val insertResponse =
            httpClient.post("$SUPABASE_HOST/rest/v1/media") {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                header("Prefer", "return=representation")
                setBody(MediaInsertDto(userProfile.userId!!, storagePath, publicUrl))
            }
        if (!insertResponse.isSuccess()) {
            return Result.failure(Exception("media record insert failed: ${insertResponse.status}"))
        }

        return Result.success(insertResponse.body<List<MediaRecord>>().first())
    }

    override suspend fun updateProfileMedia(mediaId: Long): Result<Unit> {
        val userProfile =
            authRepository.currentUser().first()
                ?: return Result.failure(Exception("No user logged in"))

        val response =
            httpClient.patch("$SUPABASE_HOST/rest/v1/profiles?id=eq.${userProfile.userId}") {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                setBody(ProfileMediaPatchDto(mediaId))
            }
        return if (response.isSuccess()) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("update profile media failed: ${response.status}"))
        }
    }

    override suspend fun attachMediaToTile(
        cardId: Int,
        tileIndex: Int,
        mediaId: Long,
    ): Result<Unit> {
        val response =
            httpClient.patch(
                "$SUPABASE_HOST/rest/v1/CompletedTiles?card_id=eq.$cardId&tile_index=eq.$tileIndex",
            ) {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                setBody(TileMediaPatchDto(mediaId))
            }
        return if (response.isSuccess()) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("attach media to tile failed: ${response.status}"))
        }
    }
}
