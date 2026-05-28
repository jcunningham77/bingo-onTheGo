package com.otg.bingo.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppConfig(
    @SerialName("show_tile_icons") val showTileIcons: Boolean = false,
    @SerialName("require_photo_to_complete_tile") val requirePhotoToCompleteTile: Boolean = false,
)
