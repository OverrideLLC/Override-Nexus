package org.override.nexus.games.engine.domain

/**
 * Constantes físicas y métricas base del motor 2D en unidades virtuales.
 *
 * Centralizar estos valores aquí facilita ajustar el *game feel* en un solo lugar
 * sin dispersar números mágicos por la simulación.
 */
object WorldMetrics {
    const val DEFAULT_WORLD_WIDTH = 16f
    const val DEFAULT_WORLD_HEIGHT = 9f

    /** Aceleración gravitatoria hacia abajo (unidades/s²). */
    const val GRAVITY = 28f

    /** Velocidad horizontal máxima al correr (unidades/s). */
    const val MOVE_SPEED = 5.4f
    const val GROUND_ACCEL = 38f
    const val GROUND_DECEL = 34f
    const val AIR_ACCEL = 22f
    const val AIR_DECEL = 10f

    /** Impulso vertical inicial del salto (unidades/s). */
    const val JUMP_SPEED = 12.0f

    /** Factor aplicado a `vy` cuando el jugador suelta el salto antes del pico. */
    const val JUMP_CUT_MULTIPLIER = 0.48f

    /** Velocidad máxima a la que el jugador puede empujar una caja en el suelo. */
    const val BOX_PUSH_SPEED = 2.8f

    /** Margen para saltar tras dejar el borde de una plataforma (en segundos). */
    const val COYOTE_TIME = 0.11f

    /** Margen para aceptar un salto pulsado justo antes de aterrizar (en segundos). */
    const val JUMP_BUFFER_TIME = 0.11f

    /** Paso fijo de simulación (60 Hz) para física determinista en cualquier dispositivo. */
    const val FIXED_DT = 1f / 60f

    /** Límite de `dt` por frame para evitar atravesar plataformas tras un tirón. */
    const val MAX_FRAME_DT = 0.05f

    /** Distancia extra alrededor del jugador para activar palancas cercanas. */
    const val INTERACT_RANGE = 0.55f
}
