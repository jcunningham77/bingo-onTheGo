package com.otg.bingo.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.applovin.mediation.MaxAd
import com.applovin.mediation.MaxAdFormat
import com.applovin.mediation.MaxAdViewAdListener
import com.applovin.mediation.MaxError
import com.applovin.mediation.ads.MaxAdView
import com.otg.bingo.analytics.AnalyticsLogger
import org.koin.compose.koinInject

@Composable
actual fun AdBannerView(
    adUnitId: String,
    screenName: String,
    modifier: Modifier,
) {
    val analyticsLogger = koinInject<AnalyticsLogger>()
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MaxAdView(adUnitId, MaxAdFormat.BANNER, context).apply {
                setListener(adImpressionListener(analyticsLogger, placement = "banner", screenName = screenName))
                loadAd()
            }
        },
    )
}

@Composable
actual fun AdMrecView(
    adUnitId: String,
    screenName: String,
    modifier: Modifier,
) {
    val analyticsLogger = koinInject<AnalyticsLogger>()
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MaxAdView(adUnitId, MaxAdFormat.MREC, context).apply {
                setListener(adImpressionListener(analyticsLogger, placement = "mrec", screenName = screenName))
                loadAd()
            }
        },
    )
}

private fun adImpressionListener(
    analyticsLogger: AnalyticsLogger,
    placement: String,
    screenName: String,
): MaxAdViewAdListener =
    object : MaxAdViewAdListener {
        override fun onAdLoaded(ad: MaxAd) {
            analyticsLogger.logEvent(
                "ad_impression",
                mapOf("placement" to placement, "screen_name" to screenName),
            )
        }

        override fun onAdClicked(ad: MaxAd) {
            analyticsLogger.logEvent(
                "ad_click",
                mapOf("placement" to placement, "screen_name" to screenName),
            )
        }

        override fun onAdLoadFailed(
            adUnitId: String,
            error: MaxError,
        ) = Unit

        override fun onAdDisplayFailed(
            ad: MaxAd,
            error: MaxError,
        ) = Unit

        override fun onAdDisplayed(ad: MaxAd) = Unit

        override fun onAdHidden(ad: MaxAd) = Unit

        override fun onAdExpanded(ad: MaxAd) = Unit

        override fun onAdCollapsed(ad: MaxAd) = Unit
    }
