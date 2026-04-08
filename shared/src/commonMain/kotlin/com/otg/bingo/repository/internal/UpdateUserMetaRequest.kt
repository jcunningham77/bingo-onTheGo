package com.otg.bingo.repository.internal

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class UpdateUserMetaRequest(
    @SerialName("data") val data: Map<String, String?>,
)
