package com.otg.bingo.repository.internal

import com.otg.bingo.Secrets
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url

private const val API_KEY_KEY = "apiKey"
private const val AUTHORIZATION_KEY = "Authorization"
private const val AUTHORIZATION_VALUE = "Bearer"

private fun supabaseHostOf(url: String): String = Url(url).host

private fun HttpRequestBuilder.isSupabaseRequest(supabaseHost: String): Boolean = url.host == supabaseHost

val SupabaseAuthPlugin =
    createClientPlugin("SupabaseAuthPlugin", ::Config) {
        val supabaseHost = pluginConfig.supabaseHost
        val tokenProvider = pluginConfig.tokenProvider
        val authCallbacks = pluginConfig.authCallbacks

        onRequest { request, _ ->
            if (!request.isSupabaseRequest(supabaseHost)) return@onRequest

            // Always add API key for Supabase traffic
            request.header(API_KEY_KEY, Secrets.supabaseAnonKey)

            // Add Authorization only if available
            val token = tokenProvider()
            if (!token.isNullOrBlank() && !request.headers.contains(AUTHORIZATION_KEY)) {
                request.header(AUTHORIZATION_KEY, "$AUTHORIZATION_VALUE $token")
            }
        }

        on(Send) { request ->
            val originalCall = proceed(request)

            // Only attempt refresh for Supabase 401s that are NOT auth endpoint calls
            // (to avoid infinite refresh loops when the refresh itself fails).
            val isAuthEndpoint = request.url.buildString().contains("/auth/v1/")
            if (originalCall.response.status == HttpStatusCode.Unauthorized && !isAuthEndpoint) {
                val refreshed = authCallbacks.onRefreshToken?.invoke() ?: false
                if (refreshed) {
                    val newToken = tokenProvider()
                    request.headers.remove(AUTHORIZATION_KEY)
                    if (!newToken.isNullOrBlank()) {
                        request.headers.append(AUTHORIZATION_KEY, "$AUTHORIZATION_VALUE $newToken")
                    }
                    proceed(request)
                } else {
                    authCallbacks.onAuthFailure?.invoke()
                    originalCall
                }
            } else {
                originalCall
            }
        }
    }

class Config {
    var supabaseHost: String = supabaseHostOf(SUPABASE_HOST)

    /**
     * Keep it sync; call sites can close over a cached value if needed.
     * If you need suspend, switch to `on(Send)` and run a suspend provider.
     */
    var tokenProvider: () -> String? = { null }

    var authCallbacks: AuthCallbackHolder = AuthCallbackHolder()
}
