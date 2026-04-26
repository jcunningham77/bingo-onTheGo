package com.otg.bingo.model

import kotlin.time.Instant

data class CardOwnerInfo(
    val username: String,
    val avatarUrl: String?,
    val createdAt: Instant,
)
