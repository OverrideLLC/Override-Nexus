package org.override.nexus.games.engine.simulation

import org.override.nexus.games.engine.domain.BoxRuntime
import org.override.nexus.games.engine.domain.BridgeRuntime
import org.override.nexus.games.engine.domain.GameEvent
import org.override.nexus.games.engine.domain.PlayerState
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.domain.WorldMetrics
import org.override.nexus.games.engine.math.Rect
import kotlin.math.abs

/**
 * Resuelve la cinemática y colisiones AABB del jugador y de las cajas empujables.
 *
 * Mantiene la lógica física aislada del manejo de señales y triggers para que sea
 * fácil de depurar, ajustar y probar de forma independiente.
 */
class PhysicsSolver {

    /**
     * Avanza la física del jugador en un paso fijo [dt].
     */
    fun stepPlayer(
        dt: Float,
        world: WorldDef,
        player: PlayerState,
        boxes: List<BoxRuntime>,
        bridges: List<BridgeRuntime>,
        isDoorOpen: Boolean,
        left: Boolean,
        right: Boolean,
        jumpJustPressed: Boolean,
        jumpJustReleased: Boolean,
        emit: (GameEvent) -> Unit,
    ) {
        updateHorizontalVelocity(dt, player, left, right)
        updateJumpTimersAndImpulse(dt, player, jumpJustPressed, jumpJustReleased, emit)

        player.vy += WorldMetrics.GRAVITY * dt

        val wasOnGround = player.onGround
        val preFallVy = player.vy
        val fullSolids = buildFullSolids(world, bridges, isDoorOpen)

        // Eje X: movimiento y empuje de cajas
        player.x = (player.x + player.vx * dt).coerceIn(0f, world.worldWidth - player.width)
        resolvePlayerHorizontal(dt, world, player, boxes, fullSolids, emit)

        // Eje Y: gravedad y plataformas (incluidas one-way)
        val prevBottom = player.bounds.bottom
        player.y += player.vy * dt
        player.onGround = false
        resolvePlayerVertical(world, player, boxes, bridges, isDoorOpen, prevBottom)

        if (!wasOnGround && player.onGround && preFallVy > 3f) {
            emit(GameEvent.Landed(preFallVy))
        }

        // Respawn si el jugador cae fuera de la sala
        if (player.y > world.worldHeight + 1f) {
            player.resetTo(world.spawn)
            emit(GameEvent.FellOut)
        }
    }

    /**
     * Aplica gravedad y soporte vertical a todas las cajas empujables.
     */
    fun stepBoxes(
        dt: Float,
        world: WorldDef,
        boxes: List<BoxRuntime>,
        bridges: List<BridgeRuntime>,
    ) {
        for (box in boxes) {
            box.vy += WorldMetrics.GRAVITY * dt
            val prevBottom = box.bounds.bottom
            box.y += box.vy * dt
            box.onGround = false

            resolveBoxVertical(box, world, bridges, prevBottom)

            if (box.y > world.worldHeight + 1f) {
                box.reset()
            }
        }
    }

    private fun updateHorizontalVelocity(
        dt: Float,
        player: PlayerState,
        left: Boolean,
        right: Boolean,
    ) {
        val dir = when {
            left && !right -> -1f
            right && !left -> 1f
            else -> 0f
        }
        val targetVx = dir * WorldMetrics.MOVE_SPEED
        val accel = when {
            dir != 0f && player.onGround -> WorldMetrics.GROUND_ACCEL
            dir == 0f && player.onGround -> WorldMetrics.GROUND_DECEL
            dir != 0f -> WorldMetrics.AIR_ACCEL
            else -> WorldMetrics.AIR_DECEL
        }
        player.vx = moveTowards(player.vx, targetVx, accel * dt)
        if (dir > 0f) player.facingRight = true
        if (dir < 0f) player.facingRight = false
    }

    private fun updateJumpTimersAndImpulse(
        dt: Float,
        player: PlayerState,
        jumpJustPressed: Boolean,
        jumpJustReleased: Boolean,
        emit: (GameEvent) -> Unit,
    ) {
        player.coyoteTimer = if (player.onGround) {
            WorldMetrics.COYOTE_TIME
        } else {
            (player.coyoteTimer - dt).coerceAtLeast(0f)
        }
        player.jumpBufferTimer = if (jumpJustPressed) {
            WorldMetrics.JUMP_BUFFER_TIME
        } else {
            (player.jumpBufferTimer - dt).coerceAtLeast(0f)
        }

        if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
            player.vy = -WorldMetrics.JUMP_SPEED
            player.onGround = false
            player.coyoteTimer = 0f
            player.jumpBufferTimer = 0f
            emit(GameEvent.Jumped)
        }

        // Corte de salto variable para permitir saltos cortos si se suelta rápido.
        if (jumpJustReleased && player.vy < 0f) {
            player.vy *= WorldMetrics.JUMP_CUT_MULTIPLIER
        }
    }

    private fun resolvePlayerHorizontal(
        dt: Float,
        world: WorldDef,
        player: PlayerState,
        boxes: List<BoxRuntime>,
        fullSolids: List<Rect>,
        emit: (GameEvent) -> Unit,
    ) {
        for (solid in fullSolids) {
            if (player.bounds.overlaps(solid)) {
                player.x = if (player.vx > 0f) solid.left - player.width else solid.right
                player.vx = 0f
            }
        }

        for (box in boxes) {
            if (!player.bounds.overlaps(box.bounds)) continue

            val pushDir = when {
                player.vx > 0f -> 1f
                player.vx < 0f -> -1f
                else -> 0f
            }
            if (pushDir != 0f && player.onGround) {
                val oldX = box.x
                box.x = (box.x + pushDir * WorldMetrics.BOX_PUSH_SPEED * dt)
                    .coerceIn(0f, world.worldWidth - box.def.rect.w)
                resolveBoxHorizontal(box, boxes, fullSolids)
                if (abs(box.x - oldX) > 0.0005f) {
                    emit(GameEvent.BoxMoved(box.def.id))
                }
            }

            if (player.bounds.overlaps(box.bounds)) {
                player.x = if (player.vx > 0f) box.bounds.left - player.width else box.bounds.right
                player.vx = 0f
            }
        }
    }

    private fun resolvePlayerVertical(
        world: WorldDef,
        player: PlayerState,
        boxes: List<BoxRuntime>,
        bridges: List<BridgeRuntime>,
        isDoorOpen: Boolean,
        prevBottom: Float,
    ) {
        for (platform in world.platforms) {
            if (!player.bounds.overlaps(platform.rect)) continue
            if (platform.oneWay) {
                // Solo aterriza sobre una plataforma one-way si el jugador venía desde arriba.
                if (player.vy >= 0f && prevBottom <= platform.rect.top + 0.14f) {
                    player.y = platform.rect.top - player.height
                    player.vy = 0f
                    player.onGround = true
                }
            } else {
                if (player.vy > 0f) {
                    player.y = platform.rect.top - player.height
                    player.onGround = true
                } else if (player.vy < 0f) {
                    player.y = platform.rect.bottom
                }
                player.vy = 0f
            }
        }

        val dynamicSolids = buildList {
            if (!isDoorOpen) add(world.door.rect)
            bridges.forEach { if (it.isSolid) add(it.def.rect) }
            boxes.forEach { add(it.bounds) }
        }
        for (solid in dynamicSolids) {
            if (!player.bounds.overlaps(solid)) continue
            if (player.vy > 0f && prevBottom <= solid.top + 0.25f) {
                player.y = solid.top - player.height
                player.onGround = true
                player.vy = 0f
            } else if (player.vy < 0f) {
                player.y = solid.bottom
                player.vy = 0f
            }
        }
    }

    private fun resolveBoxHorizontal(
        moving: BoxRuntime,
        allBoxes: List<BoxRuntime>,
        fullSolids: List<Rect>,
    ) {
        for (solid in fullSolids) {
            val mb = moving.bounds
            if (mb.overlaps(solid)) {
                moving.x = if (mb.centerX < solid.centerX) solid.left - moving.def.rect.w else solid.right
            }
        }
        for (other in allBoxes) {
            if (other === moving) continue
            val mb = moving.bounds
            val ob = other.bounds
            if (mb.overlaps(ob)) {
                moving.x = if (mb.centerX < ob.centerX) ob.left - moving.def.rect.w else ob.right
            }
        }
    }

    private fun resolveBoxVertical(
        box: BoxRuntime,
        world: WorldDef,
        bridges: List<BridgeRuntime>,
        prevBottom: Float,
    ) {
        for (platform in world.platforms) {
            if (!box.bounds.overlaps(platform.rect)) continue
            val canLand = if (platform.oneWay) {
                box.vy >= 0f && prevBottom <= platform.rect.top + 0.14f
            } else {
                box.vy > 0f
            }
            if (canLand) {
                box.y = platform.rect.top - box.def.rect.h
                box.vy = 0f
                box.onGround = true
            }
        }
        for (bridge in bridges) {
            if (!bridge.isSolid) continue
            if (box.bounds.overlaps(bridge.def.rect) && box.vy >= 0f && prevBottom <= bridge.def.rect.top + 0.2f) {
                box.y = bridge.def.rect.top - box.def.rect.h
                box.vy = 0f
                box.onGround = true
            }
        }
    }

    private fun buildFullSolids(
        world: WorldDef,
        bridges: List<BridgeRuntime>,
        isDoorOpen: Boolean,
    ): List<Rect> = buildList {
        world.platforms.forEach { if (!it.oneWay) add(it.rect) }
        bridges.forEach { if (it.isSolid) add(it.def.rect) }
        if (!isDoorOpen) add(world.door.rect)
    }

    private fun moveTowards(current: Float, target: Float, maxDelta: Float): Float =
        when {
            abs(target - current) <= maxDelta -> target
            target > current -> current + maxDelta
            else -> current - maxDelta
        }
}
