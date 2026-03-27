package com.otg.bingo

import platform.Foundation.NSBundle

actual object Secrets {
    actual val supabaseUrl: String =
        NSBundle.mainBundle.infoDictionary?.get("SUPABASE_URL") as? String
            ?: error("SUPABASE_URL missing from Info.plist — add it to Secrets.xcconfig")

    actual val supabaseAnonKey: String =
        NSBundle.mainBundle.infoDictionary?.get("SUPABASE_ANON_KEY") as? String
            ?: error("SUPABASE_ANON_KEY missing from Info.plist — add it to Secrets.xcconfig")
}
