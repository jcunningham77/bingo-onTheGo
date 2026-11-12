package com.otg.bingo.subscription

import com.otg.bingo.Secrets
import com.otg.bingo.analytics.AnalyticsLogger
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.model.UserAppConfig
import com.otg.bingo.repository.UserConfigRepository
import com.otg.bingo.util.loggi
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.PurchasesDelegate
import com.revenuecat.purchases.kmp.ktx.awaitCustomerInfo
import com.revenuecat.purchases.kmp.ktx.awaitOfferings
import com.revenuecat.purchases.kmp.ktx.awaitPurchase
import com.revenuecat.purchases.kmp.ktx.awaitRestore
import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.PurchasesException
import com.revenuecat.purchases.kmp.models.PurchasesTransactionException
import com.revenuecat.purchases.kmp.models.StoreProduct
import com.revenuecat.purchases.kmp.models.StoreTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * [EntitlementRepository] backed by RevenueCat. Configures the SDK eagerly on construction (a
 * Koin singleton, so this happens once per app launch) and keeps [subscriptionStatus] current via
 * RevenueCat's [PurchasesDelegate] push updates, not just on-demand fetches.
 */
class RevenueCatEntitlementRepository(
    private val analyticsLogger: AnalyticsLogger,
    private val crashReporter: CrashReporter,
    private val userConfigRepository: UserConfigRepository,
    scope: CoroutineScope,
    private val entitlementId: String = "premium",
) : EntitlementRepository {
    @Suppress("ktlint:standard:backing-property-naming")
    private val _customerInfo = MutableStateFlow<CustomerInfo?>(null)

    @Suppress("ktlint:standard:backing-property-naming")
    private val _localAdFreeOverride = MutableStateFlow(false)

    init {
        Purchases.configure(PurchasesConfiguration.Builder(Secrets.revenuecatApiKey).build())
        Purchases.sharedInstance.delegate =
            object : PurchasesDelegate {
                override fun onCustomerInfoUpdated(customerInfo: CustomerInfo) {
                    _customerInfo.value = customerInfo
                }

                override fun onPurchasePromoProduct(
                    product: StoreProduct,
                    startPurchase: (
                        onError: (error: PurchasesError, userCancelled: Boolean) -> Unit,
                        onSuccess: (storeTransaction: StoreTransaction, customerInfo: CustomerInfo) -> Unit,
                    ) -> Unit,
                ) {
                    startPurchase(
                        { error, _ -> crashReporter.recordException(Exception("Promo purchase failed: $error")) },
                        { _, customerInfo -> _customerInfo.value = customerInfo },
                    )
                }
            }
        scope.launch {
            runCatching { Purchases.sharedInstance.awaitCustomerInfo() }
                .onSuccess { _customerInfo.value = it }
                .onFailure { crashReporter.recordException(it) }
        }
    }

    override val subscriptionStatus: Flow<SubscriptionStatus> =
        _customerInfo.asStateFlow().map { it.toSubscriptionStatus(entitlementId) }

    override val isAdFree: Flow<Boolean> =
        combine(
            subscriptionStatus,
            _localAdFreeOverride.asStateFlow(),
            userConfigRepository.getUserConfig().map { it.getOrDefault(UserAppConfig()).adsDisabled },
        ) { status, override, remoteAdsDisabled ->
            status.isActive || override || remoteAdsDisabled
        }

    override fun setLocalAdFreeOverride(enabled: Boolean) {
        _localAdFreeOverride.value = enabled
    }

    override suspend fun getOfferings(): Result<List<SubscriptionPackage>> =
        runCatching {
            val offerings = Purchases.sharedInstance.awaitOfferings()
            val current = offerings.current ?: return Result.success(emptyList())
            current.availablePackages.map { pkg ->
                SubscriptionPackage(
                    identifier = pkg.identifier,
                    title = pkg.storeProduct.title,
                    description = pkg.storeProduct.localizedDescription.orEmpty(),
                    priceFormatted = pkg.storeProduct.price.formatted,
                )
            }
        }.onFailure { throwable ->
            loggi("getOfferings error: $throwable")
            if (throwable !is PurchasesException) crashReporter.recordException(throwable)
        }

    override suspend fun purchase(packageIdentifier: String): Result<Unit> =
        runCatching {
            val offerings = Purchases.sharedInstance.awaitOfferings()
            val current = offerings.current ?: error("No current offering configured in RevenueCat")
            val packageToPurchase =
                current.availablePackages.find { it.identifier == packageIdentifier }
                    ?: error("Package $packageIdentifier not found in current offering")
            val result = Purchases.sharedInstance.awaitPurchase(packageToPurchase)
            _customerInfo.value = result.customerInfo
            analyticsLogger.logEvent("purchase_completed", mapOf("package_id" to packageIdentifier))
        }.onFailure { throwable ->
            loggi("purchase error: $throwable")
            val userCancelled = (throwable as? PurchasesTransactionException)?.userCancelled == true
            analyticsLogger.logEvent(
                "purchase_failed",
                mapOf("package_id" to packageIdentifier, "user_cancelled" to userCancelled),
            )
            if (!userCancelled) crashReporter.recordException(throwable)
        }

    override suspend fun restorePurchases(): Result<Unit> =
        runCatching {
            val customerInfo = Purchases.sharedInstance.awaitRestore()
            _customerInfo.value = customerInfo
            analyticsLogger.logEvent("purchases_restored")
        }.onFailure { throwable ->
            loggi("restorePurchases error: $throwable")
            crashReporter.recordException(throwable)
        }
}

private fun CustomerInfo?.toSubscriptionStatus(entitlementId: String): SubscriptionStatus {
    val entitlement = this?.entitlements?.all?.get(entitlementId) ?: return SubscriptionStatus.NotSubscribed
    return SubscriptionStatus(
        isActive = entitlement.isActive,
        willRenew = entitlement.willRenew,
        expirationDateMillis = entitlement.expirationDateMillis,
    )
}
