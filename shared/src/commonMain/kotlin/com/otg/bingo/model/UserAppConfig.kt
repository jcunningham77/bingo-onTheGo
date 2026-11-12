package com.otg.bingo.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserAppConfig(
    @SerialName("ads_disabled") val adsDisabled: Boolean = false,
)
