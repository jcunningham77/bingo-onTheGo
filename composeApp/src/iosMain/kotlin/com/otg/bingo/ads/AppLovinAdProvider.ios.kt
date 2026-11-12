package com.otg.bingo.ads

import cocoapods.AppLovinSDK.ALMediationProviderMAX
import cocoapods.AppLovinSDK.ALSdk
import cocoapods.AppLovinSDK.ALSdkInitializationConfiguration
import com.otg.bingo.model.AdConfig
import kotlinx.cinterop.ExperimentalForeignApi

actual fun AdConfig.platformBannerAdUnitId(): String = bannerAdUnitIdIos

actual fun AdConfig.platformMrecAdUnitId(): String = mrecAdUnitIdIos

actual class AppLovinAdProvider actual constructor() : AdProvider {
    @OptIn(ExperimentalForeignApi::class)
    actual override fun initialize(
        sdkKey: String,
        platformContext: Any?,
    ) {
        if (sdkKey.isBlank()) return
        val initConfig =
            ALSdkInitializationConfiguration.configurationWithSdkKey(sdkKey) { builder ->
                builder?.mediationProvider = ALMediationProviderMAX
            }
        ALSdk.shared().initializeWithConfiguration(initConfig, completionHandler = {})
    }
}
