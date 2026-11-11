package com.otg.bingo.subscription

data class SubscriptionPackage(
    val identifier: String,
    val title: String,
    val description: String,
    val priceFormatted: String,
)
