package com.otg.bingo.repository

import com.otg.bingo.analytics.AnalyticsLogger
import com.otg.bingo.analytics.CrashReporter
import com.otg.bingo.model.Card
import com.otg.bingo.model.CardOwnerInfo
import com.otg.bingo.model.CardTile
import com.otg.bingo.model.GameTheme
import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.model.TileCompletionData
import com.otg.bingo.repository.internal.CardCompletedDto
import com.otg.bingo.repository.internal.CardIdDto
import com.otg.bingo.repository.internal.CardUserDto
import com.otg.bingo.repository.internal.CompletedTileWithMediaDto
import com.otg.bingo.repository.internal.ProfileDto
import com.otg.bingo.repository.internal.SUPABASE_HOST
import com.otg.bingo.repository.internal.SupabaseRealtimeClient
import com.otg.bingo.repository.internal.isSuccess
import com.otg.bingo.util.loggi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge

class BingoRepositoryImpl(
    val httpClient: HttpClient,
    val authRepository: AuthRepository,
    val realtimeClient: SupabaseRealtimeClient,
    val analyticsLogger: AnalyticsLogger,
    val crashReporter: CrashReporter,
) : BingoRepository {
    // Our own writes, so lists refresh without waiting on realtime.
    private val localCardChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override suspend fun getGameThemes(): Result<List<GameTheme>> {
        val themesHttpResponse = httpClient.get("${SUPABASE_HOST}/rest/v1/GameTheme")

        return if (themesHttpResponse.isSuccess()) {
            Result.success(themesHttpResponse.body<List<GameTheme>>())
        } else {
            Result.failure(Exception("GET game themes failed"))
        }
    }

    override suspend fun getCardTilesForTheme(gameThemeId: Int): Result<List<CardTile>> {
        val cardTilesResponse =
            httpClient.get("${SUPABASE_HOST}/rest/v1/CardTiles?game_theme_id=eq.$gameThemeId")

        return if (cardTilesResponse.isSuccess()) {
            Result.success(cardTilesResponse.body<List<CardTile>>())
        } else {
            Result.failure(Exception("GET game themes failed"))
        }
    }

    override suspend fun getCard(cardId: Int): Result<Card> {
        val response = httpClient.get("${SUPABASE_HOST}/rest/v1/Card?select=id,created_at,completed,verified,GameTheme(*)&id=eq.$cardId")
        if (!response.isSuccess()) return Result.failure(Exception("GET card failed"))
        return response
            .body<List<Card>>()
            .firstOrNull()
            ?.let { Result.success(it) }
            ?: Result.failure(Exception("Card not found"))
    }

    override suspend fun getCardTilesForCard(cardId: Int): Result<List<CardTile>> {
        val cardResponse =
            httpClient.get("${SUPABASE_HOST}/rest/v1/Card?select=id,created_at,completed,verified,GameTheme(*)&id=eq.$cardId")

        if (!cardResponse.isSuccess()) {
            return Result.failure(Exception("GET saved game failed"))
        }

        val card =
            cardResponse.body<List<Card>>().firstOrNull()
                ?: return Result.failure(Exception("Card not found"))

        // TODO replace this when we have card tiles per card persisted
        return getCardTilesForTheme(card.gameTheme.id)
    }

    override suspend fun getCardOwnerInfo(cardId: Int): Result<CardOwnerInfo> {
        val cardResponse = httpClient.get("${SUPABASE_HOST}/rest/v1/Card?select=user_id,created_at&id=eq.$cardId")
        if (!cardResponse.isSuccess()) return Result.failure(Exception("GET card failed"))
        val cardDto =
            cardResponse.body<List<CardUserDto>>().firstOrNull()
                ?: return Result.failure(Exception("Card not found"))

        val profileResponse = httpClient.get("${SUPABASE_HOST}/rest/v1/profiles?select=username,avatar_url&id=eq.${cardDto.userId}")
        if (!profileResponse.isSuccess()) return Result.failure(Exception("GET profile failed"))
        val profileDto =
            profileResponse.body<List<ProfileDto>>().firstOrNull()
                ?: return Result.failure(Exception("Profile not found"))

        return Result.success(
            CardOwnerInfo(
                username = profileDto.username,
                avatarUrl = profileDto.avatarUrl,
                createdAt = cardDto.createdAt,
            ),
        )
    }

    override suspend fun getCompletedTileIndices(cardId: Int): Result<Map<Int, TileCompletionData>> {
        val response =
            httpClient.get(
                "${SUPABASE_HOST}/rest/v1/CompletedTiles?card_id=eq.$cardId&select=tile_index,verified,media(public_url)",
            )
        return if (response.isSuccess()) {
            Result.success(
                response
                    .body<List<CompletedTileWithMediaDto>>()
                    .associate { it.tileIndex to TileCompletionData(it.media?.publicUrl, it.verified) },
            )
        } else {
            Result.failure(Exception("GET completed tiles failed"))
        }
    }

    override suspend fun setTileCompleted(
        cardId: Int,
        tileIndex: Int,
        completed: Boolean,
    ): Result<Unit> =
        if (completed) {
            val response =
                httpClient.post("${SUPABASE_HOST}/rest/v1/CompletedTiles") {
                    header(HttpHeaders.ContentType, ContentType.Application.Json)
                    setBody(mapOf("card_id" to cardId, "tile_index" to tileIndex))
                }
            if (response.isSuccess()) Result.success(Unit) else Result.failure(Exception("POST completed tile failed"))
        } else {
            val response = httpClient.delete("${SUPABASE_HOST}/rest/v1/CompletedTiles?card_id=eq.$cardId&tile_index=eq.$tileIndex")
            if (response.isSuccess()) Result.success(Unit) else Result.failure(Exception("DELETE completed tile failed"))
        }

    override suspend fun getCardCompleted(cardId: Int): Result<Boolean> {
        val response = httpClient.get("${SUPABASE_HOST}/rest/v1/Card?id=eq.$cardId&select=completed")
        return if (response.isSuccess()) {
            val dto =
                response.body<List<CardCompletedDto>>().firstOrNull()
                    ?: return Result.failure(Exception("Card not found"))
            Result.success(dto.completed)
        } else {
            Result.failure(Exception("GET card completed failed"))
        }
    }

    override suspend fun incompleteCardIdForTheme(gameThemeId: Int): Result<Int?> {
        val userId =
            authRepository.currentUser().first()?.userId
                ?: return Result.failure(Exception("No user logged in"))
        val response =
            httpClient.get(
                "${SUPABASE_HOST}/rest/v1/Card?game_theme_id=eq.$gameThemeId&completed=eq.false&user_id=eq.$userId&select=id",
            )
        return if (response.isSuccess()) {
            Result.success(response.body<List<CardIdDto>>().firstOrNull()?.id)
        } else {
            Result.failure(Exception("GET incomplete card check failed"))
        }
    }

    override suspend fun deleteCard(cardId: Int): Result<Unit> {
        val deleteTilesResponse = httpClient.delete("${SUPABASE_HOST}/rest/v1/CompletedTiles?card_id=eq.$cardId")
        if (!deleteTilesResponse.isSuccess()) {
            return Result.failure(Exception("DELETE completed tiles failed"))
        }
        val deleteCardResponse = httpClient.delete("${SUPABASE_HOST}/rest/v1/Card?id=eq.$cardId")
        if (!deleteCardResponse.isSuccess()) return Result.failure(Exception("DELETE card failed"))
        localCardChanges.tryEmit(Unit)
        return Result.success(Unit)
    }

    override suspend fun saveCard(gameThemeId: Int): Result<Int> {
        val saveCardResponse =
            httpClient.post(urlString = "${SUPABASE_HOST}/rest/v1/Card") {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                header("Prefer", "return=representation")
                setBody(mapOf("game_theme_id" to gameThemeId))
            }

        loggi("result = $saveCardResponse")
        if (!saveCardResponse.isSuccess()) {
            val exception = Exception("Supabase exception")
            crashReporter.recordException(exception)
            return Result.failure(exception)
        }

        val newCardId =
            saveCardResponse.body<List<CardIdDto>>().firstOrNull()?.id
                ?: run {
                    val exception = Exception("Card ID not returned")
                    crashReporter.recordException(exception)
                    return Result.failure(exception)
                }

        httpClient.post("${SUPABASE_HOST}/rest/v1/CompletedTiles") {
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            setBody(mapOf("card_id" to newCardId, "tile_index" to 12))
        }

        analyticsLogger.logEvent("card_created", mapOf("game_theme_id" to gameThemeId.toLong()))
        return Result.success(newCardId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun myCards(): Flow<Result<List<Card>>> =
        authRepository
            .currentUser()
            .flatMapLatest { userProfile ->
                if (userProfile == null) {
                    loggi("user profile is null")
                    flowOf(Result.failure(Exception("No user logged in")))
                } else {
                    flow {
                        // 1. Initial fetch — show data immediately on load
                        emit(fetchMyCards(userProfile.userId))
                        // 2. Re-fetch whenever Card or CompletedTiles rows change
                        merge(realtimeClient.tableChanges("Card", "CompletedTiles"), localCardChanges).collect {
                            emit(fetchMyCards(userProfile.userId))
                        }
                    }
                }
            }

    private suspend fun fetchMyCards(userId: String?): Result<List<Card>> {
        val url =
            "$SUPABASE_HOST/rest/v1/card_progress" +
                "?select=id,created_at,completed,verified,percentage_completion,GameTheme(*)" +
                "&user_id=eq.$userId" +
                "&order=created_at.desc"
        val response = httpClient.get(urlString = url)
        return if (response.isSuccess()) {
            Result.success(response.body<List<Card>>())
        } else {
            loggi("get my cards failed with $response")
            Result.failure(Exception("GET my cards failed"))
        }
    }

    override fun cardsForUser(userId: String): Flow<Result<List<Card>>> =
        flow {
            val url =
                "$SUPABASE_HOST/rest/v1/card_progress" +
                    "?select=id,created_at,completed,verified,percentage_completion,GameTheme(*)" +
                    "&user_id=eq.$userId" +
                    "&order=created_at.desc"
            val response = httpClient.get(urlString = url)
            emit(
                if (response.isSuccess()) {
                    Result.success(response.body<List<Card>>())
                } else {
                    loggi("get cards for user $userId failed with $response")
                    Result.failure(Exception("GET cards for user failed"))
                },
            )
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun leaderboard(): Flow<Result<List<LeaderboardUser>>> =
        authRepository
            .currentUser()
            .flatMapLatest { userProfile ->
                if (userProfile == null) {
                    loggi("leaderboard: user profile is null")
                    flowOf(Result.failure(Exception("No user logged in")))
                } else {
                    flow {
                        // 1. Initial fetch — show data immediately on load
                        emit(fetchLeaderboard())
                        // 2. Re-fetch whenever Card or CompletedTiles rows change
                        realtimeClient.tableChanges("Card", "CompletedTiles").collect {
                            emit(fetchLeaderboard())
                        }
                    }
                }
            }

    private suspend fun fetchLeaderboard(): Result<List<LeaderboardUser>> {
        val url =
            "$SUPABASE_HOST/rest/v1/leaderboard_summary" +
                "?select=user_id,username,avatar_url,card_count,completed_card_count,avg_progress_percent"
        val response =
            httpClient.get(urlString = url)
        return if (response.isSuccess()) {
            Result.success(response.body<List<LeaderboardUser>>())
        } else {
            loggi("leaderboard fetch failed with $response")
            Result.failure(Exception("GET leaderboard failed"))
        }
    }
}
