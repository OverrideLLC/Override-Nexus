package org.override.nexus.games.engine.domain

/**
 * Instantánea inmutable de las entradas del jugador para un paso de simulación.
 * Los campos `*JustPressed` se consumen una sola vez por pulsación.
 */
data class InputState(
    val left: Boolean = false,
    val right: Boolean = false,
    val jumpHeld: Boolean = false,
    val jumpJustPressed: Boolean = false,
    val interactJustPressed: Boolean = false,
)
