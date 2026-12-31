package org.override.nexus.games.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Gestiona el progreso entre salas, el estado de completado y el prompt contextual.
 * No guarda estado físico de 60 fps para evitar recomposiciones innecesarias.
 */
class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onNearbyPromptChanged(prompt: String?) {
        if (_uiState.value.nearbyPrompt != prompt) {
            _uiState.update { it.copy(nearbyPrompt = prompt) }
        }
    }

    fun onLevelCompleted() {
        _uiState.update { state ->
            if (state.levelCompleted) {
                state
            } else {
                state.copy(
                    levelCompleted = true,
                    allCompleted = state.levelIndex >= state.totalLevels - 1,
                )
            }
        }
    }

    fun selectLevel(index: Int) {
        _uiState.update { state ->
            val clamped = index.coerceIn(0, state.totalLevels - 1)
            state.copy(
                levelIndex = clamped,
                levelCompleted = false,
                allCompleted = false,
                nearbyPrompt = null,
            )
        }
    }

    fun nextLevel() {
        _uiState.update { state ->
            val nextIndex = if (state.levelIndex < state.totalLevels - 1) {
                state.levelIndex + 1
            } else {
                0
            }
            state.copy(
                levelIndex = nextIndex,
                levelCompleted = false,
                allCompleted = false,
                nearbyPrompt = null,
            )
        }
    }

    fun restartLevel() {
        _uiState.update {
            it.copy(
                levelCompleted = false,
                allCompleted = false,
                nearbyPrompt = null,
            )
        }
    }
}
