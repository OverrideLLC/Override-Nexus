package org.override.nexus.games.engine.simulation

import org.override.nexus.games.engine.domain.BoxRuntime
import org.override.nexus.games.engine.domain.GameEvent
import org.override.nexus.games.engine.domain.PlayerState
import org.override.nexus.games.engine.domain.TriggerKind
import org.override.nexus.games.engine.domain.TriggerRuntime
import org.override.nexus.games.engine.domain.WorldMetrics
import org.override.nexus.games.engine.math.Rect

/**
 * Actualiza el estado de las palancas y placas de presión en función de la posición
 * del jugador y de las cajas empujables.
 */
class TriggerSystem {

    /**
     * Evalúa todos los [triggers] y devuelve el texto contextual de interacción
     * cuando el jugador está cerca de una palanca.
     */
    fun update(
        player: PlayerState,
        boxes: List<BoxRuntime>,
        triggers: List<TriggerRuntime>,
        interactJustPressed: Boolean,
        emit: (GameEvent) -> Unit,
    ): String? {
        val pb = player.bounds
        val playerFootBox = footSensor(pb)
        val interactBox = Rect(
            x = pb.x - WorldMetrics.INTERACT_RANGE,
            y = pb.y - WorldMetrics.INTERACT_RANGE * 0.5f,
            w = pb.w + WorldMetrics.INTERACT_RANGE * 2f,
            h = pb.h + WorldMetrics.INTERACT_RANGE,
        )

        var prompt: String? = null
        var interacted = false

        for (trigger in triggers) {
            when (trigger.def.kind) {
                TriggerKind.PLATE -> {
                    val wasActive = trigger.active
                    val pressedByPlayer = playerFootBox.overlaps(trigger.def.rect)
                    val pressedByBox = boxes.any { footSensor(it.bounds).overlaps(trigger.def.rect) }
                    val nowActive = pressedByPlayer || pressedByBox
                    trigger.active = nowActive
                    trigger.playerNearby = false
                    if (nowActive != wasActive) {
                        emit(GameEvent.PlateChanged(trigger.def.id, nowActive))
                    }
                }

                TriggerKind.LEVER -> {
                    val near = interactBox.overlaps(trigger.def.rect)
                    trigger.playerNearby = near
                    if (near) {
                        prompt = if (trigger.active) {
                            "Usar: apagar ${trigger.def.label}"
                        } else {
                            "Usar: encender ${trigger.def.label}"
                        }
                        if (interactJustPressed && !interacted) {
                            trigger.active = !trigger.active
                            interacted = true
                            emit(GameEvent.LeverToggled(trigger.def.id, trigger.active))
                        }
                    }
                }
            }
        }

        return prompt
    }

    /** Franja estrecha en la base de un cuerpo para detectar contacto con placas de presión. */
    private fun footSensor(bounds: Rect): Rect = Rect(
        x = bounds.x + 0.05f,
        y = bounds.bottom - 0.18f,
        w = bounds.w - 0.1f,
        h = 0.25f,
    )
}
