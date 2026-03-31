package com.otg.bingo.repository

import com.otg.bingo.model.Card
import com.otg.bingo.model.CardTile
import com.otg.bingo.model.GameTheme
import com.otg.bingo.model.LeaderboardCard
import kotlinx.coroutines.flow.Flow

interface BingoRepository {
    suspend fun getGameThemes(): Result<List<GameTheme>>

    suspend fun getCardTilesForTheme(gameThemeId: Int): Result<List<CardTile>>

    suspend fun saveCard(gameThemeId: Int): Result<Unit>

    suspend fun getCardTilesForCard(cardId: Int): Result<List<CardTile>>

    fun myCards(): Flow<Result<List<Card>>>

    fun leaderboard(): Flow<Result<List<LeaderboardCard>>>
}
