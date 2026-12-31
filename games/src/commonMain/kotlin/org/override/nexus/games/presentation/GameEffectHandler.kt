package org.override.nexus.games.presentation

import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.engine.camera.Camera2D
import org.override.nexus.games.engine.domain.GameEvent
import org.override.nexus.games.engine.effects.ParticleSystem
import org.override.nexus.games.engine.simulation.PlatformerSimulation
import org.override.nexus.games.render.GamePalette

/**
 * Traduce los [GameEvent] emitidos por `:games:engine` en retroalimentación visual
 * (partículas y *screen shake*) y sensorial ([GameFeedback]).
 */
internal fun handleGameEvents(
    events: List<GameEvent>,
    level: LevelDef,
    simulation: PlatformerSimulation,
    camera: Camera2D,
    particles: ParticleSystem,
    feedback: GameFeedback,
    onLevelCompleted: () -> Unit,
) {
    for (event in events) {
        when (event) {
            GameEvent.Jumped -> {
                particles.emitDust(
                    x = simulation.player.bounds.centerX,
                    y = simulation.player.bounds.bottom,
                    count = 5,
                )
                feedback.onJump()
            }

            is GameEvent.Landed -> {
                particles.emitDust(
                    x = simulation.player.bounds.centerX,
                    y = simulation.player.bounds.bottom,
                    count = 7,
                )
                if (event.impactSpeed > 13f) camera.shake(intensity = 0.07f, duration = 0.1f)
            }

            is GameEvent.LeverToggled -> {
                feedback.onLeverToggle(event.active)
                val trigger = simulation.triggers.find { it.def.id == event.triggerId } ?: continue
                particles.emitSparks(
                    x = trigger.def.rect.centerX,
                    y = trigger.def.rect.centerY,
                    count = 10,
                    color = if (event.active) GamePalette.WireOn else GamePalette.LeverOff,
                )
            }

            is GameEvent.PlateChanged -> {
                if (!event.active) continue
                feedback.onPlateActivated()
                val trigger = simulation.triggers.find { it.def.id == event.triggerId } ?: continue
                particles.emitSparks(
                    x = trigger.def.rect.centerX,
                    y = trigger.def.rect.top,
                    count = 8,
                    color = GamePalette.DoorOpenGlow,
                )
            }

            is GameEvent.DoorStateChanged -> {
                if (!event.open) continue
                feedback.onDoorOpened()
                camera.shake(intensity = 0.12f, duration = 0.18f)
                particles.emitSparks(
                    x = level.world.door.rect.centerX,
                    y = level.world.door.rect.centerY,
                    count = 16,
                    color = GamePalette.DoorOpenGlow,
                )
            }

            is GameEvent.BridgeStateChanged -> {
                if (event.active) camera.shake(intensity = 0.09f, duration = 0.14f)
            }

            is GameEvent.SlotValueChanged -> {
                if (event.value == null) continue
                feedback.onSlotChanged()
                val slot = simulation.slots.find { it.def.id == event.slotId } ?: continue
                particles.emitSparks(
                    x = slot.def.rect.centerX,
                    y = slot.def.rect.top,
                    count = 10,
                    color = GamePalette.SlotActive,
                )
            }

            GameEvent.FellOut -> {
                feedback.onFellOut()
                camera.shake(intensity = 0.14f, duration = 0.2f)
            }

            is GameEvent.BoxMoved -> Unit
            GameEvent.LevelCompleted -> {
                feedback.onLevelCompleted()
                onLevelCompleted()
            }
        }
    }
}
