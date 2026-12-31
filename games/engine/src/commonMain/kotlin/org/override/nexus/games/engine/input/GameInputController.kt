package org.override.nexus.games.engine.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import org.override.nexus.games.engine.domain.InputState

/**
 * Unifica entradas multitáctiles y de teclado físico en un único [InputState].
 *
 * Permite mantener pulsadas direcciones mientras se salta o interactúa sin conflictos
 * entre fuentes de entrada.
 */
class GameInputController {
    private var touchLeft = false
    private var touchRight = false
    private var touchJumpHeld = false
    private var keyLeft = false
    private var keyRight = false
    private var keyJumpHeld = false
    private var jumpQueued = false
    private var interactQueued = false

    fun setTouchLeft(pressed: Boolean) {
        touchLeft = pressed
    }

    fun setTouchRight(pressed: Boolean) {
        touchRight = pressed
    }

    fun setTouchJump(pressed: Boolean) {
        if (pressed && !touchJumpHeld) jumpQueued = true
        touchJumpHeld = pressed
    }

    fun queueInteract() {
        interactQueued = true
    }

    /** Procesa un evento de teclado (`WASD`, flechas, `Espacio`, `E`/`Enter`). */
    fun handleKeyEvent(key: Key, type: KeyEventType): Boolean {
        val isDown = type == KeyEventType.KeyDown
        val isUp = type == KeyEventType.KeyUp
        return when (key) {
            Key.DirectionLeft, Key.A -> {
                if (isDown) keyLeft = true else if (isUp) keyLeft = false
                true
            }
            Key.DirectionRight, Key.D -> {
                if (isDown) keyRight = true else if (isUp) keyRight = false
                true
            }
            Key.Spacebar, Key.W, Key.DirectionUp -> {
                if (isDown) {
                    if (!keyJumpHeld) jumpQueued = true
                    keyJumpHeld = true
                } else if (isUp) {
                    keyJumpHeld = false
                }
                true
            }
            Key.E, Key.Enter -> {
                if (isDown) interactQueued = true
                true
            }
            else -> false
        }
    }

    /** Devuelve la instantánea actual y limpia los disparadores de un solo frame. */
    fun consumeInput(): InputState {
        val snapshot = InputState(
            left = touchLeft || keyLeft,
            right = touchRight || keyRight,
            jumpHeld = touchJumpHeld || keyJumpHeld,
            jumpJustPressed = jumpQueued,
            interactJustPressed = interactQueued,
        )
        jumpQueued = false
        interactQueued = false
        return snapshot
    }

    /** Restablece todas las banderas (útil al cambiar o reiniciar de sala). */
    fun clear() {
        touchLeft = false
        touchRight = false
        touchJumpHeld = false
        keyLeft = false
        keyRight = false
        keyJumpHeld = false
        jumpQueued = false
        interactQueued = false
    }
}

/** Conecta eventos de teclado físico con [controller] mediante Compose. */
fun Modifier.platformerKeyboardInput(controller: GameInputController): Modifier =
    onPreviewKeyEvent { event -> controller.handleKeyEvent(event.key, event.type) }
