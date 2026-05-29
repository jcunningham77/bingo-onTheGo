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

    fun build(
        tokenStore: AuthTokenStore,
        authCallbacks: AuthCallbackHolder = AuthCallbackHolder(),
    ): HttpClient {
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
                install(SupabaseAuthPlugin) {
                    tokenProvider = { tokenStore.getAuthToken() }
                    this.authCallbacks = authCallbacks
                }
            }
        return client
    }

    /**
     * A minimal client used exclusively for Supabase Realtime WebSocket connections.
     * Intentionally has no auth plugin — the anon key is passed via URL query param
     * and user-level auth is sent in the channel join message, so there is no risk
     * of an expired Bearer token causing a 401 on the upgrade request.
     */
    fun buildWebSocketClient(): HttpClient =
        HttpClient {
            applyPlatformEngineConfig()
            install(WebSockets)
        }
}

/** Applied inside the [HttpClient] builder before any plugins are installed. */
expect fun HttpClientConfig<*>.applyPlatformEngineConfig()

expect fun charlesUrl(): Url?

expect fun isReachable(
    url: Url,
    timeoutMs: Int = 1000,
): Boolean
