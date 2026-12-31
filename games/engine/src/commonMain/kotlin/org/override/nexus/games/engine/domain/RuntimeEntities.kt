package org.override.nexus.games.engine.domain

import org.override.nexus.games.engine.math.Rect
import org.override.nexus.games.engine.math.Vec2
import kotlin.math.abs

/** Estado visual de animación derivado de la física actual del jugador. */
enum class PlayerAnimState {
    IDLE,
    RUN,
    JUMP,
    FALL,
}

/** Estado físico mutable del jugador durante la simulación de una sala. */
class PlayerState(
    spawn: Vec2,
    val width: Float = 0.68f,
    val height: Float = 0.92f,
) {
    var x: Float = spawn.x
    var y: Float = spawn.y
    var vx: Float = 0f
    var vy: Float = 0f
    var onGround: Boolean = false
    var facingRight: Boolean = true
    var coyoteTimer: Float = 0f
    var jumpBufferTimer: Float = 0f

    val bounds: Rect
        get() = Rect(x, y, width, height)

    val animState: PlayerAnimState
        get() = when {
            !onGround && vy < -0.5f -> PlayerAnimState.JUMP
            !onGround -> PlayerAnimState.FALL
            abs(vx) > 0.25f -> PlayerAnimState.RUN
            else -> PlayerAnimState.IDLE
        }

    /** Restaura la posición y velocidades del jugador al punto de aparición. */
    fun resetTo(spawn: Vec2) {
        x = spawn.x
        y = spawn.y
        vx = 0f
        vy = 0f
        onGround = false
        facingRight = true
        coyoteTimer = 0f
        jumpBufferTimer = 0f
    }
}

/** Estado en tiempo de ejecución de una palanca o placa de presión. */
class TriggerRuntime(val def: TriggerDef) {
    var active: Boolean = def.initialActive
    var playerNearby: Boolean = false

    fun reset() {
        active = def.initialActive
        playerNearby = false
    }
}

/** Estado en tiempo de ejecución de una caja empujable. */
class BoxRuntime(val def: PushableBoxDef) {
    var x: Float = def.rect.x
    var y: Float = def.rect.y
    var vx: Float = 0f
    var vy: Float = 0f
    var onGround: Boolean = false

    val bounds: Rect
        get() = Rect(x, y, def.rect.w, def.rect.h)

    fun reset() {
        x = def.rect.x
        y = def.rect.y
        vx = 0f
        vy = 0f
        onGround = false
    }
}

/** Estado en tiempo de ejecución de un puente controlado por señal. */
class BridgeRuntime(val def: BridgeDef) {
    var active: Boolean = false
    var progress: Float = 0f

    /** Indica si actualmente bloquea/sostiene al jugador y a las cajas. */
    val isSolid: Boolean
        get() = if (def.solidWhenActive) active else !active
}

/** Estado en tiempo de ejecución de una ranura de variable / báscula. */
class ValueSlotRuntime(val def: ValueSlotDef) {
    var currentValue: Int? = def.defaultValue
    var placedBoxId: String? = null

    /** Indica si actualmente hay una caja ocupando la ranura. */
    val hasBox: Boolean
        get() = placedBoxId != null

    fun reset() {
        currentValue = def.defaultValue
        placedBoxId = null
    }
}
