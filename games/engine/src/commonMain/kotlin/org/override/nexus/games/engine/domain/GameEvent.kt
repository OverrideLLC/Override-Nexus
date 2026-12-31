package org.override.nexus.games.engine.domain

/**
 * Eventos discretos emitidos por la simulación en cada paso.
 *
 * Permiten que la capa de presentación dispare audio, háptica, partículas o
 * sacudidas de cámara sin acoplar efectos al motor físico.
 */
sealed interface GameEvent {
    data object Jumped : GameEvent
    data class Landed(val impactSpeed: Float) : GameEvent
    data class LeverToggled(val triggerId: String, val active: Boolean) : GameEvent
    data class PlateChanged(val triggerId: String, val active: Boolean) : GameEvent
    data class BoxMoved(val boxId: String) : GameEvent
    data class DoorStateChanged(val open: Boolean) : GameEvent
    data class BridgeStateChanged(val bridgeId: String, val active: Boolean) : GameEvent
    data class SlotValueChanged(
        val slotId: String,
        val variableName: String,
        val boxId: String?,
        val value: Int?,
    ) : GameEvent
    data object FellOut : GameEvent
    data object LevelCompleted : GameEvent
}
