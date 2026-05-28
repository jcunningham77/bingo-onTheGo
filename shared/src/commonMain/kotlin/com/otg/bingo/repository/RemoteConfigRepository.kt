package com.otg.bingo.repository

import com.otg.bingo.model.AppConfig

interface RemoteConfigRepository {
    suspend fun getConfig(): Result<AppConfig>
}
