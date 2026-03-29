package com.otg.bingo.repository.internal

import kotlinx.serialization.Serializable

@Serializable
data class EmailPasswordRequest(
    val email: String,
    val password: String,
)

/**
 * Sign-up response: if [accessToken] is present the user is immediately signed in
 * (Supabase email confirmation disabled). If null, a confirmation email was sent.
 */
@Serializable
data class SignUpResponse(
    @kotlinx.serialization.SerialName("access_token") val accessToken: String? = null,
    @kotlinx.serialization.SerialName("token_type") val tokenType: String? = null,
    @kotlinx.serialization.SerialName("expires_in") val expiresIn: Long? = null,
    @kotlinx.serialization.SerialName("refresh_token") val refreshToken: String? = null,
    @kotlinx.serialization.SerialName("user") val user: User? = null,
)
