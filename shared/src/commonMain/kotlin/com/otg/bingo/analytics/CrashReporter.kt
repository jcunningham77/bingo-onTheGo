package com.otg.bingo.analytics

interface CrashReporter {
    fun recordException(throwable: Throwable)

    fun log(message: String)

    fun setUserId(userId: String?)
}
