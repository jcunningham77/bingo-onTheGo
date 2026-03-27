package com.otg.bingo.repository.internal

import com.otg.bingo.Secrets
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header

private const val API_KEY_KEY = "apiKey"
private const val AUTHORIZATION_KEY = "Authorization"
private const val AUTHORIZATION_VALUE = "Bearer"

internal val SUPABASE_HOST get() = Secrets.supabaseUrl

fun HttpRequestBuilder.addSupabaseHeaders(authToken: String) {
    header(AUTHORIZATION_KEY, "$AUTHORIZATION_VALUE $authToken")
    header(API_KEY_KEY, Secrets.supabaseAnonKey)
}
