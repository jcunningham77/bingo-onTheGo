package com.otg.bingo.repository.internal

import com.otg.bingo.util.loggi
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.ProxyBuilder
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.http.Url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object HttpClientFactory {
    private lateinit var client: HttpClient

    fun build(tokenStore: AuthTokenStore): HttpClient {
        client =
            HttpClient {
                applyPlatformEngineConfig()
                charlesUrl()
                    ?.takeIf { isReachable(it) }
                    ?.let {
                        loggi("charles proxy is reachable, configuring: $it")
                        engine { proxy = ProxyBuilder.http(it) }
                    } ?: loggi("charles proxy not configured or unreachable, skipping")
                install(HttpTimeout) {
                    socketTimeoutMillis = 30_000
                    connectTimeoutMillis = 15_000
                    requestTimeoutMillis = 30_000
                }
                install(ContentNegotiation) {
                    json(
                        Json {
                            ignoreUnknownKeys = true
                            isLenient = true
                        },
                    )
                }
                install(WebSockets)
                install(SupabaseAuthPlugin) {
                    tokenProvider = { tokenStore.getAuthToken() }
                }
            }
        return client
    }
}

/** Applied inside the [HttpClient] builder before any plugins are installed. */
expect fun HttpClientConfig<*>.applyPlatformEngineConfig()

expect fun charlesUrl(): Url?

expect fun isReachable(
    url: Url,
    timeoutMs: Int = 1000,
): Boolean
