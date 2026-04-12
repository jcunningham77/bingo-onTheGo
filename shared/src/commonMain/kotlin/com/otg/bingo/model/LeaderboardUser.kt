package com.otg.bingo.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LeaderboardUser(
    @SerialName("user_id") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("card_count") val cardCount: Int,
    @SerialName("completed_card_count") val completedCardCount: Int,
    @SerialName("avg_progress_percent") val avgProgressPercent: Float = 0f,
)
