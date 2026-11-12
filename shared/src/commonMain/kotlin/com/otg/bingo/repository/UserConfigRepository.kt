package com.otg.bingo.repository

import com.otg.bingo.model.UserAppConfig
import kotlinx.coroutines.flow.Flow

interface UserConfigRepository {
    fun getUserConfig(): Flow<Result<UserAppConfig>>
}
