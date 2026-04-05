package com.otg.bingo.repository.internal

import io.ktor.client.HttpClientConfig
import io.ktor.http.Url

actual fun HttpClientConfig<*>.applyPlatformEngineConfig() {
    // Darwin engine handles HTTP/2 cleanly; no overrides needed.
}

actual fun charlesUrl(): Url? = null

actual fun isReachable(
    url: Url,
    timeoutMs: Int,
): Boolean = false
