package com.otg.bingo.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import cocoapods.AppLovinSDK.MAAd
import cocoapods.AppLovinSDK.MAAdFormat
import cocoapods.AppLovinSDK.MAAdView
import cocoapods.AppLovinSDK.MAAdViewAdDelegateProtocol
import cocoapods.AppLovinSDK.MAError
import com.otg.bingo.analytics.AnalyticsLogger
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.compose.koinInject
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun AdBannerView(
    adUnitId: String,
    screenName: String,
    modifier: Modifier,
) {
    val analyticsLogger = koinInject<AnalyticsLogger>()
    UIKitView(
        factory = {
            MAAdView(adUnitIdentifier = adUnitId, adFormat = MAAdFormat.banner).apply {
                delegate = AdImpressionDelegate(analyticsLogger, placement = "banner", screenName = screenName)
                loadAd()
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun AdMrecView(
    adUnitId: String,
    screenName: String,
    modifier: Modifier,
) {
    val analyticsLogger = koinInject<AnalyticsLogger>()
    UIKitView(
        factory = {
            MAAdView(adUnitIdentifier = adUnitId, adFormat = MAAdFormat.mrec).apply {
                delegate = AdImpressionDelegate(analyticsLogger, placement = "mrec", screenName = screenName)
                loadAd()
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalForeignApi::class)
private class AdImpressionDelegate(
    private val analyticsLogger: AnalyticsLogger,
    private val placement: String,
    private val screenName: String,
) : NSObject(),
    MAAdViewAdDelegateProtocol {
    override fun didLoadAd(ad: MAAd) {
        analyticsLogger.logEvent("ad_impression", mapOf("placement" to placement, "screen_name" to screenName))
    }

    override fun didClickAd(ad: MAAd) {
        analyticsLogger.logEvent("ad_click", mapOf("placement" to placement, "screen_name" to screenName))
    }

    override fun didFailToLoadAdForAdUnitIdentifier(
        adUnitIdentifier: String,
        withError: MAError,
    ) = Unit

    override fun didFailToDisplayAd(
        ad: MAAd,
        withError: MAError,
    ) = Unit

    override fun didDisplayAd(ad: MAAd) = Unit

    override fun didHideAd(ad: MAAd) = Unit

    override fun didExpandAd(ad: MAAd) = Unit

    override fun didCollapseAd(ad: MAAd) = Unit
}
