package org.override.nexus.games.engine.domain

import org.override.nexus.games.engine.math.Rect
import org.override.nexus.games.engine.math.Vec2
import kotlinx.serialization.Serializable

/** Tipo de activador interactivo presente en una sala. */
@Serializable
enum class TriggerKind {
    /** Palanca alternable: cambia entre encendido/apagado al pulsar Interactuar cerca. */
    LEVER,

    /** Placa de presión: permanece activa solo mientras el jugador o una caja la pisan. */
    PLATE,
}

/** Plataforma estática. Si [oneWay] es `true`, permite atravesarla saltando desde abajo. */
@Serializable
data class PlatformDef(
    val rect: Rect,
    val oneWay: Boolean = false,
)

/** Definición inmutable de una palanca o placa de presión. */
@Serializable
data class TriggerDef(
    val id: String,
    val label: String,
    val rect: Rect,
    val kind: TriggerKind,
    val initialActive: Boolean = false,
)

/** Definición de una caja empujable que también puede portar un valor numérico. */
@Serializable
data class PushableBoxDef(
    val id: String,
    val label: String,
    val rect: Rect,
    val value: Int = 1,
)

/**
 * Puente o plataforma activable controlada por una señal booleana.
 *
 * @property solidWhenActive Si es `true`, el puente es sólido cuando [signalId] vale `true`.
 */
@Serializable
data class BridgeDef(
    val id: String,
    val rect: Rect,
    val signalId: String,
    val solidWhenActive: Boolean = true,
)

/** Puerta de salida que se abre cuando [signalId] se evalúa como `true`. */
@Serializable
data class DoorDef(
    val id: String,
    val rect: Rect,
    val signalId: String,
)

/**
 * Zona física (ranura de variable o báscula) que lee el valor de la caja colocada encima
 * y lo comunica al evaluador lógico bajo el nombre de variable [variableName].
 *
 * @property defaultValue Valor usado cuando no hay ninguna caja colocada (o `null` si queda vacía).
 */
@Serializable
data class ValueSlotDef(
    val id: String,
    val label: String,
    val variableName: String,
    val rect: Rect,
    val defaultValue: Int? = null,
)

/**
 * Definición serializable completa de la geometría física de una sala.
 * Permite construir o cargar niveles desde código o JSON sin depender de UI ni lógica.
 */
@Serializable
data class WorldDef(
    val spawn: Vec2,
    val platforms: List<PlatformDef>,
    val triggers: List<TriggerDef>,
    val door: DoorDef,
    val boxes: List<PushableBoxDef> = emptyList(),
    val bridges: List<BridgeDef> = emptyList(),
    val valueSlots: List<ValueSlotDef> = emptyList(),
    val worldWidth: Float = WorldMetrics.DEFAULT_WORLD_WIDTH,
    val worldHeight: Float = WorldMetrics.DEFAULT_WORLD_HEIGHT,
)
