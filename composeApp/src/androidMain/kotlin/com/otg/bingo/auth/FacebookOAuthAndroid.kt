package com.otg.bingo.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.otg.bingo.repository.internal.SUPABASE_HOST

private const val OAUTH_REDIRECT_URI = "com.otg.bingo://oauth/callback"

class FacebookOAuthAndroid(
    private val context: Context,
) {
    fun beginSignIn() {
        val authUrl =
            "$SUPABASE_HOST/auth/v1/authorize" +
                "?provider=facebook" +
                "&redirect_to=${Uri.encode(OAUTH_REDIRECT_URI)}"
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(authUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            },
        )
    }
}
