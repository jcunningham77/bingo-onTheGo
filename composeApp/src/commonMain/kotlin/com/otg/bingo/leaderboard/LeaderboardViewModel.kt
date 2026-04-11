package com.otg.bingo.leaderboard

import com.otg.bingo.model.LeaderboardUser
import com.otg.bingo.repository.BingoRepository
import kotlinx.coroutines.flow.Flow

class LeaderboardViewModel(
    val repository: BingoRepository,
) {
    fun leaderboardUsers(): Flow<Result<List<LeaderboardUser>>> = repository.leaderboard()
}
