package com.otg.bingo.ads

import com.otg.bingo.model.AdConfig

expect fun AdConfig.platformBannerAdUnitId(): String

expect fun AdConfig.platformMrecAdUnitId(): String

interface AdProvider {
    /**
     * Idempotent — safe to call every app launch. [platformContext] is the Android
     * `Application`/`Context` on Android (ignored on iOS), threaded through the same way as
     * [dev.gitlive.firebase.initialize]'s platformContext param.
     */
    fun initialize(
        sdkKey: String,
        platformContext: Any?,
    )
}

class NullAdProvider : AdProvider {
    override fun initialize(
        sdkKey: String,
        platformContext: Any?,
    ) = Unit
}

expect class AppLovinAdProvider() : AdProvider {
    override fun initialize(
        sdkKey: String,
        platformContext: Any?,
    )
}
