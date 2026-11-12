package com.otg.bingo

import platform.Foundation.NSBundle

actual object Secrets {
    actual val supabaseUrl: String =
        NSBundle.mainBundle.infoDictionary?.get("SUPABASE_URL") as? String
            ?: error("SUPABASE_URL missing from Info.plist — add it to Secrets.xcconfig")

    actual val supabaseAnonKey: String =
        NSBundle.mainBundle.infoDictionary?.get("SUPABASE_ANON_KEY") as? String
            ?: error("SUPABASE_ANON_KEY missing from Info.plist — add it to Secrets.xcconfig")

    actual val revenuecatApiKey: String =
        NSBundle.mainBundle.infoDictionary?.get("REVENUECAT_API_KEY") as? String
            ?: error("REVENUECAT_API_KEY missing from Info.plist — add it to Secrets.xcconfig")

    // Optional: empty until the AppLovin MAX account exists, unlike the required secrets above.
    actual val appLovinSdkKey: String =
        NSBundle.mainBundle.infoDictionary?.get("APPLOVIN_SDK_KEY") as? String ?: ""
}
