package com.otg.bingo.model

/**
 * Platform-agnostic view of [AppConfig]'s ad-related fields. Everything defaults to "off" so a
 * failed/not-yet-fetched remote config never accidentally shows ads.
 */
data class AdConfig(
    val enabled: Boolean = false,
    val bannerEnabled: Boolean = false,
    val mrecEnabled: Boolean = false,
    val mrecScreens: Set<String> = emptySet(),
    val bannerAdUnitIdAndroid: String = "",
    val bannerAdUnitIdIos: String = "",
    val mrecAdUnitIdAndroid: String = "",
    val mrecAdUnitIdIos: String = "",
)

fun AppConfig.toAdConfig(): AdConfig =
    AdConfig(
        enabled = adsEnabled,
        bannerEnabled = bannerAdsEnabled,
        mrecEnabled = mrecAdsEnabled,
        mrecScreens = mrecScreens.toSet(),
        bannerAdUnitIdAndroid = bannerAdUnitIdAndroid,
        bannerAdUnitIdIos = bannerAdUnitIdIos,
        mrecAdUnitIdAndroid = mrecAdUnitIdAndroid,
        mrecAdUnitIdIos = mrecAdUnitIdIos,
    )
