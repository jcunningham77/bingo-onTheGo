package com.otg.bingo.subscription

data class SubscriptionStatus(
    val isActive: Boolean,
    val willRenew: Boolean,
    val expirationDateMillis: Long?,
) {
    companion object {
        val NotSubscribed = SubscriptionStatus(isActive = false, willRenew = false, expirationDateMillis = null)
    }
}
