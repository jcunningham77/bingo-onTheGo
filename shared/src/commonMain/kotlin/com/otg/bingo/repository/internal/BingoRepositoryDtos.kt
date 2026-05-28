package com.otg.bingo.repository.internal

import com.otg.bingo.model.InstantSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
internal data class CardIdDto(
    @SerialName("id") val id: Int,
)

@Serializable
internal data class CompletedTileIndexDto(
    @SerialName("tile_index") val tileIndex: Int,
)

@Serializable
internal data class CardCompletedDto(
    @SerialName("completed") val completed: Boolean,
)

@Serializable
internal data class CompletedTileWithMediaDto(
    @SerialName("tile_index") val tileIndex: Int,
    @SerialName("media") val media: TileMediaUrlDto? = null,
    @SerialName("verified") val verified: Boolean = false,
)

@Serializable
internal data class TileMediaUrlDto(
    @SerialName("public_url") val publicUrl: String,
)

@Serializable
internal data class CardUserDto(
    @SerialName("user_id") val userId: String,
    @SerialName("created_at") @Serializable(with = InstantSerializer::class) val createdAt: Instant,
)

@Serializable
internal data class ProfileDto(
    @SerialName("username") val username: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)
