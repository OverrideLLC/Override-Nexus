package org.override.nexus.games.engine.render

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.override.nexus.games.engine.domain.PlayerAnimState

/** Recorte individual dentro de una hoja de sprites (`sprite sheet`). */
data class SpriteFrame(
    val sheet: ImageBitmap,
    val srcOffset: IntOffset,
    val srcSize: IntSize,
)

/** Secuencia ordenada de [SpriteFrame] con velocidad de reproducción en cuadros/seg. */
data class SpriteClip(
    val frames: List<SpriteFrame>,
    val fps: Float = 8f,
    val loop: Boolean = true,
)

/**
 * Animador por cuadros preparado para hojas de sprites PNG almacenadas en `:resources`.
 */
class SpriteAnimator(
    private val clips: Map<PlayerAnimState, SpriteClip>,
) {
    private var currentState: PlayerAnimState = PlayerAnimState.IDLE
    private var timeInClip: Float = 0f

    fun reset() {
        currentState = PlayerAnimState.IDLE
        timeInClip = 0f
    }

    /** Avanza el reloj interno y devuelve el cuadro correspondiente a [state]. */
    fun update(dt: Float, state: PlayerAnimState): SpriteFrame? {
        if (state != currentState) {
            currentState = state
            timeInClip = 0f
        } else {
            timeInClip += dt
        }

        val clip = clips[currentState] ?: clips[PlayerAnimState.IDLE] ?: return null
        if (clip.frames.isEmpty()) return null

        val rawIndex = (timeInClip * clip.fps).toInt()
        val index = if (clip.loop) {
            rawIndex % clip.frames.size
        } else {
            rawIndex.coerceAtMost(clip.frames.lastIndex)
        }
        return clip.frames[index]
    }
}
