package org.override.nexus.games.presentation

import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.levels.PrototypeLevels

/**
 * Estado inmutable de la pantalla principal de juego.
 */
data class GameUiState(
    val levelIndex: Int = 0,
    val totalLevels: Int = PrototypeLevels.all.size,
    val levelCompleted: Boolean = false,
    val allCompleted: Boolean = false,
    val nearbyPrompt: String? = null,
) {
    /** Definición de la sala actualmente activa. */
    val currentLevel: LevelDef
        get() = PrototypeLevels.all[levelIndex]
}
