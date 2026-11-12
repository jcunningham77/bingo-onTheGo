package com.otg.bingo.ads

import android.content.Context
import com.applovin.sdk.AppLovinSdk
import com.applovin.sdk.AppLovinSdkInitializationConfiguration
import com.otg.bingo.model.AdConfig

actual fun AdConfig.platformBannerAdUnitId(): String = bannerAdUnitIdAndroid

actual fun AdConfig.platformMrecAdUnitId(): String = mrecAdUnitIdAndroid

actual class AppLovinAdProvider actual constructor() : AdProvider {
    actual override fun initialize(
        sdkKey: String,
        platformContext: Any?,
    ) {
        if (sdkKey.isBlank()) return
        val context = platformContext as? Context ?: return
        val initConfig =
            AppLovinSdkInitializationConfiguration
                .builder(sdkKey, context)
                .setMediationProvider("max")
                .build()
        AppLovinSdk.getInstance(context).initialize(initConfig) {}
    }
}
