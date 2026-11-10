package com.otg.bingo.analytics

interface AnalyticsLogger {
    fun logEvent(
        name: String,
        params: Map<String, Any> = emptyMap(),
    )
}
