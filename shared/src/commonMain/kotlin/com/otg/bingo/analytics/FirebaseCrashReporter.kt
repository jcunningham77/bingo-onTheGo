package com.otg.bingo.analytics

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.crashlytics.crashlytics

class FirebaseCrashReporter : CrashReporter {
    override fun recordException(throwable: Throwable) {
        Firebase.crashlytics.recordException(throwable)
    }

    override fun log(message: String) {
        Firebase.crashlytics.log(message)
    }

    override fun setUserId(userId: String?) {
        Firebase.crashlytics.setUserId(userId.orEmpty())
    }
}
