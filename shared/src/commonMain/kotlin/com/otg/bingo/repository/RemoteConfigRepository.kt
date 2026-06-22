package com.otg.bingo.repository

import com.otg.bingo.model.AppConfig
import kotlinx.coroutines.flow.Flow

interface RemoteConfigRepository {
    fun getConfig(): Flow<Result<AppConfig>>
}
