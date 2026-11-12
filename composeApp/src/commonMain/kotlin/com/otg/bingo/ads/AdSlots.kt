package com.otg.bingo.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.otg.bingo.model.AdConfig
import com.otg.bingo.subscription.EntitlementRepository
import kotlinx.coroutines.flow.StateFlow
import org.koin.compose.koinInject

/**
 * Persistent bottom banner (see [com.otg.bingo.AppScaffold]). No-ops (zero size, no SDK call)
 * when ad-free or the remote kill switch is off — never shows a stale/placeholder ad.
 */
@Composable
fun AdBannerSlot(modifier: Modifier = Modifier) {
    val entitlementRepository = koinInject<EntitlementRepository>()
    val adConfigFlow = koinInject<StateFlow<AdConfig>>()
    // Defaults to ad-free until the real status is known, so a subscriber never sees a flash of ads.
    val isAdFree by entitlementRepository.isAdFree.collectAsState(initial = true)
    val adConfig by adConfigFlow.collectAsState()
    val adUnitId = adConfig.platformBannerAdUnitId()

    if (!isAdFree && adConfig.enabled && adConfig.bannerEnabled && adUnitId.isNotBlank()) {
        AdBannerView(adUnitId = adUnitId, screenName = "global", modifier = modifier)
    }
}

/** MREC slot for a specific screen, additionally gated by [AdConfig.mrecScreens]. */
@Composable
fun AdMrecSlot(
    screenName: String,
    modifier: Modifier = Modifier,
) {
    val entitlementRepository = koinInject<EntitlementRepository>()
    val adConfigFlow = koinInject<StateFlow<AdConfig>>()
    val isAdFree by entitlementRepository.isAdFree.collectAsState(initial = true)
    val adConfig by adConfigFlow.collectAsState()
    val adUnitId = adConfig.platformMrecAdUnitId()

    val shouldShow =
        !isAdFree &&
            adConfig.enabled &&
            adConfig.mrecEnabled &&
            screenName in adConfig.mrecScreens &&
            adUnitId.isNotBlank()

    if (shouldShow) {
        AdMrecView(adUnitId = adUnitId, screenName = screenName, modifier = modifier)
    }
}
