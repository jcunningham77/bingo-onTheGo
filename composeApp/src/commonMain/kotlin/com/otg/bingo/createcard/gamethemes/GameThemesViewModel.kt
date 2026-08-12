package com.otg.bingo.createcard.gamethemes

import com.otg.bingo.model.GameTheme
import com.otg.bingo.repository.BingoRepository

// Deliberately lifecycle-unaware: ViewModels in this app are plain Kotlin classes
// (not AndroidX ViewModel) so the same code works across all KMP targets.
class GameThemesViewModel(
    val repository: BingoRepository,
) {
    suspend fun gameThemes(): Result<List<GameTheme>> = repository.getGameThemes()
}
