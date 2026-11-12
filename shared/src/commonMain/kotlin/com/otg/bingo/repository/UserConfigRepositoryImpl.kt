package com.otg.bingo.repository

import com.otg.bingo.model.UserAppConfig
import com.otg.bingo.repository.internal.SUPABASE_HOST
import com.otg.bingo.repository.internal.SupabaseRealtimeClient
import com.otg.bingo.repository.internal.isSuccess
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * RLS scopes `user_app_config` to the signed-in user via their JWT, so no row exists for most
 * users (the default, ads-enabled experience) — an empty result set is success, not a failure.
 */
class UserConfigRepositoryImpl(
    private val httpClient: HttpClient,
    private val realtimeClient: SupabaseRealtimeClient,
) : UserConfigRepository {
    override fun getUserConfig(): Flow<Result<UserAppConfig>> =
        flow {
            emit(fetchUserConfig())
            realtimeClient.tableChanges("user_app_config").collect {
                emit(fetchUserConfig())
            }
        }

    private suspend fun fetchUserConfig(): Result<UserAppConfig> {
        val response = httpClient.get("$SUPABASE_HOST/rest/v1/user_app_config?limit=1")
        return if (response.isSuccess()) {
            Result.success(response.body<List<UserAppConfig>>().firstOrNull() ?: UserAppConfig())
        } else {
            Result.failure(Exception("User config fetch failed: ${response.status}"))
        }
    }
}
