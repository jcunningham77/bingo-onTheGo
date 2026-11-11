package com.otg.bingo.subscription

import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for subscription/ad-free status. [isAdFree] is the combined flag later
 * phases (ads) read from: it is true when the user has an active subscription OR a local override
 * is set (a debug/QA toggle now, a per-user ad-config override once that lands) — never conflated
 * with [subscriptionStatus] directly, so an override never has to fake a subscription to work.
 */
interface EntitlementRepository {
    val isAdFree: Flow<Boolean>
    val subscriptionStatus: Flow<SubscriptionStatus>

    /** Debug/QA toggle to preview the ad-free UX without a real purchase. */
    fun setLocalAdFreeOverride(enabled: Boolean)

    suspend fun getOfferings(): Result<List<SubscriptionPackage>>

    suspend fun purchase(packageIdentifier: String): Result<Unit>

    suspend fun restorePurchases(): Result<Unit>
}
