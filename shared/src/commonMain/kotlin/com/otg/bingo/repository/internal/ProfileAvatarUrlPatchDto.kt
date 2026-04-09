package com.otg.bingo.repository.internal

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProfileAvatarUrlPatchDto(
    @SerialName("avatar_url") val avatarUrl: String,
)
