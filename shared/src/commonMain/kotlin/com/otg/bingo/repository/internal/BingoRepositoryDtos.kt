package com.otg.bingo.repository.internal

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
)

@Serializable
internal data class TileMediaUrlDto(
    @SerialName("public_url") val publicUrl: String,
)
