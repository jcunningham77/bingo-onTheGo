package com.otg.bingo

/**
 * Platform-specific secret values injected at build time.
 *
 * Android: values come from BuildConfig fields (gradle.properties / local.properties)
 * iOS:     values come from Info.plist entries backed by Secrets.xcconfig
 */
expect object Secrets {
    val supabaseUrl: String
    val supabaseAnonKey: String
    val revenuecatApiKey: String

    /** Empty until the AppLovin MAX account exists — [com.otg.bingo.ads.AdProvider] no-ops then. */
    val appLovinSdkKey: String
}
