package com.otg.bingo.repository

import com.otg.bingo.model.AppConfig
import com.otg.bingo.repository.internal.SUPABASE_HOST
import com.otg.bingo.repository.internal.SupabaseRealtimeClient
import com.otg.bingo.repository.internal.isSuccess
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class RemoteConfigRepositoryImpl(
    private val httpClient: HttpClient,
    private val realtimeClient: SupabaseRealtimeClient,
) : RemoteConfigRepository {
    override fun getConfig(): Flow<Result<AppConfig>> =
        flow {
            emit(fetchConfig())
            realtimeClient.tableChanges("app_config").collect {
                emit(fetchConfig())
            }
        }

    private suspend fun fetchConfig(): Result<AppConfig> {
        val response = httpClient.get("${SUPABASE_HOST}/rest/v1/app_config?id=eq.1&limit=1")
        return if (response.isSuccess()) {
            Result.success(response.body<List<AppConfig>>().first())
        } else {
            Result.failure(Exception("Remote config fetch failed: ${response.status}"))
        }
    }
}
