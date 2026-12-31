package org.override.nexus.games.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Puerto de retroalimentación sensorial (háptica y futuro audio) para eventos del juego.
 * Centraliza los efectos aquí para conectar `SoundController` más adelante sin tocar la lógica.
 */
interface GameFeedback {
    fun onJump() {}
    fun onLeverToggle(active: Boolean) {}
    fun onPlateActivated() {}
    fun onSlotChanged() {}
    fun onDoorOpened() {}
    fun onLevelCompleted() {}
    fun onFellOut() {}
}

/** Implementación multiplataforma basada en [HapticFeedback] de Compose. */
private class ComposeHapticFeedback(
    private val haptic: HapticFeedback,
) : GameFeedback {
    override fun onLeverToggle(active: Boolean) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    override fun onPlateActivated() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    override fun onSlotChanged() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    override fun onDoorOpened() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    override fun onLevelCompleted() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    override fun onFellOut() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}

@Composable
internal fun rememberGameFeedback(): GameFeedback {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { ComposeHapticFeedback(haptic) }
}
