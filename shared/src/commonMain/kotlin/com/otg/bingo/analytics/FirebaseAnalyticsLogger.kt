package com.otg.bingo.analytics

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.analytics.analytics

class FirebaseAnalyticsLogger : AnalyticsLogger {
    override fun logEvent(
        name: String,
        params: Map<String, Any>,
    ) {
        Firebase.analytics.logEvent(name, params.ifEmpty { null })
    }
}
