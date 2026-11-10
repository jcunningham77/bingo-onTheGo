package com.otg.bingo

import android.app.Application
import com.otg.bingo.di.initKoin
import com.otg.bingo.repository.internal.initSecureSettings

class AndroidApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initSecureSettings(this.applicationContext)
        initKoin(this)
    }
}
