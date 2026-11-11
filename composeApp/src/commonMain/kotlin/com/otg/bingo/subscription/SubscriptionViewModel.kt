package com.otg.bingo.subscription

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class SubscriptionViewModel(
    private val entitlementRepository: EntitlementRepository,
) {
    val subscriptionStatus: Flow<SubscriptionStatus> = entitlementRepository.subscriptionStatus

    private val _uiState = MutableStateFlow<SubscriptionUiState>(SubscriptionUiState.Loading)
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SubscriptionUiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SubscriptionUiEvent> = _events.asSharedFlow()

    private val _purchasingPackageId = MutableStateFlow<String?>(null)
    val purchasingPackageId: StateFlow<String?> = _purchasingPackageId.asStateFlow()

    suspend fun loadOfferings() {
        _uiState.value = SubscriptionUiState.Loading
        entitlementRepository.getOfferings().fold(
            onSuccess = { packages ->
                _uiState.value =
                    if (packages.isEmpty()) {
                        SubscriptionUiState.Error("No subscription plans are available right now")
                    } else {
                        SubscriptionUiState.Content(packages)
                    }
            },
            onFailure = {
                _uiState.value = SubscriptionUiState.Error("Couldn't load subscription plans, please try again")
            },
        )
    }

    suspend fun purchase(packageIdentifier: String) {
        _purchasingPackageId.value = packageIdentifier
        entitlementRepository.purchase(packageIdentifier).fold(
            onSuccess = { _events.tryEmit(SubscriptionUiEvent.PurchaseSuccess) },
            onFailure = { _events.tryEmit(SubscriptionUiEvent.PurchaseFailed) },
        )
        _purchasingPackageId.value = null
    }

    suspend fun restorePurchases() {
        entitlementRepository.restorePurchases().fold(
            onSuccess = { _events.tryEmit(SubscriptionUiEvent.RestoreSuccess) },
            onFailure = { _events.tryEmit(SubscriptionUiEvent.RestoreFailed) },
        )
    }

    /** Debug/QA toggle to preview the ad-free UX without a real purchase. */
    fun setLocalAdFreeOverride(enabled: Boolean) {
        entitlementRepository.setLocalAdFreeOverride(enabled)
    }

    sealed interface SubscriptionUiState {
        data object Loading : SubscriptionUiState

        data class Content(
            val packages: List<SubscriptionPackage>,
        ) : SubscriptionUiState

        data class Error(
            val message: String,
        ) : SubscriptionUiState
    }

    sealed interface SubscriptionUiEvent {
        data object PurchaseSuccess : SubscriptionUiEvent

        data object PurchaseFailed : SubscriptionUiEvent

        data object RestoreSuccess : SubscriptionUiEvent

        data object RestoreFailed : SubscriptionUiEvent
    }
}
