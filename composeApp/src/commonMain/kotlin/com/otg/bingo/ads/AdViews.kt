package com.otg.bingo.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Renders a MAX banner ad view. Each platform's AndroidView/UIKitView factory creates it.
 * [screenName] tags impression/click analytics — see [com.otg.bingo.AppScaffoldViewModel].
 */
@Composable
expect fun AdBannerView(
    adUnitId: String,
    screenName: String,
    modifier: Modifier = Modifier,
)

/** Renders a MAX MREC (300x250) ad view. */
@Composable
expect fun AdMrecView(
    adUnitId: String,
    screenName: String,
    modifier: Modifier = Modifier,
)
