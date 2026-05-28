package com.otg.bingo.repository

import com.otg.bingo.model.Card
import com.otg.bingo.model.CardOwnerInfo
import com.otg.bingo.model.CardTile
import com.otg.bingo.model.GameTheme
import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.model.TileCompletionData
import kotlinx.coroutines.flow.Flow

interface BingoRepository {
    suspend fun getGameThemes(): Result<List<GameTheme>>

    suspend fun getCardTilesForTheme(gameThemeId: Int): Result<List<CardTile>>

    suspend fun saveCard(gameThemeId: Int): Result<Int>

    suspend fun getCard(cardId: Int): Result<Card>

    suspend fun getCardTilesForCard(cardId: Int): Result<List<CardTile>>

    suspend fun getCardOwnerInfo(cardId: Int): Result<CardOwnerInfo>

    suspend fun getCompletedTileIndices(cardId: Int): Result<Map<Int, TileCompletionData>>

    suspend fun setTileCompleted(
        cardId: Int,
        tileIndex: Int,
        completed: Boolean,
    ): Result<Unit>

    suspend fun getCardCompleted(cardId: Int): Result<Boolean>

    suspend fun hasIncompleteCardForTheme(gameThemeId: Int): Result<Boolean>

    fun myCards(): Flow<Result<List<Card>>>

    fun cardsForUser(userId: String): Flow<Result<List<Card>>>

    suspend fun deleteCard(cardId: Int): Result<Unit>

    fun leaderboard(): Flow<Result<List<LeaderboardUser>>>
}
