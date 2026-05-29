package com.otg.bingo.repository.internal

class AuthCallbackHolder {
    var onRefreshToken: (suspend () -> Boolean)? = null
    var onAuthFailure: (() -> Unit)? = null
}
