package com.otg.bingo

import com.otg.bingo.shared.BuildConfig

actual object Secrets {
    actual val supabaseUrl: String = BuildConfig.SUPABASE_URL
    actual val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY
    actual val revenuecatApiKey: String = BuildConfig.REVENUECAT_API_KEY
    actual val appLovinSdkKey: String = BuildConfig.APPLOVIN_SDK_KEY
}
