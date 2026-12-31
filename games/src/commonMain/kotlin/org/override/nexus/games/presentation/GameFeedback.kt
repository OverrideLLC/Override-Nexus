package org.override.nexus.games.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import org.override.nexus.shared.audio.GameSound
import org.override.nexus.shared.audio.SoundEffectPlayer
import org.override.nexus.shared.audio.rememberSoundEffectPlayer

/**
 * Puerto de retroalimentación sensorial (audio sintetizado + háptica) para eventos del juego.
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

/** Implementación multiplataforma que combina [SoundEffectPlayer] y [HapticFeedback]. */
private class CompositeGameFeedback(
    private val haptic: HapticFeedback,
    private val sound: SoundEffectPlayer,
    private val isSoundEnabled: () -> Boolean,
) : GameFeedback {
    private fun playSound(effect: GameSound) {
        if (isSoundEnabled()) sound.play(effect)
    }

    override fun onJump() {
        playSound(GameSound.JUMP)
    }

    override fun onLeverToggle(active: Boolean) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playSound(if (active) GameSound.LEVER_ON else GameSound.LEVER_OFF)
    }

    override fun onPlateActivated() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playSound(GameSound.PLATE)
    }

    override fun onSlotChanged() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playSound(GameSound.SLOT)
    }

    override fun onDoorOpened() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playSound(GameSound.DOOR_OPEN)
    }

    override fun onLevelCompleted() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playSound(GameSound.LEVEL_COMPLETE)
    }

    override fun onFellOut() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playSound(GameSound.FELL_OUT)
    }
}

@Composable
internal fun rememberGameFeedback(
    soundEnabled: () -> Boolean = { true },
): GameFeedback {
    val haptic = LocalHapticFeedback.current
    val sound = rememberSoundEffectPlayer()
    return remember(haptic, sound) {
        CompositeGameFeedback(haptic = haptic, sound = sound, isSoundEnabled = soundEnabled)
    }
}
