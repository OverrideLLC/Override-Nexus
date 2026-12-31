package org.override.nexus.games.levels

import org.override.nexus.games.engine.domain.PlatformDef
import org.override.nexus.games.engine.math.Rect

/**
 * Helpers reutilizables para construir límites de sala consistentes sin repetir coordenadas.
 */
internal object RoomBuilders {
    const val WALL_THICKNESS = 0.5f
    const val FLOOR_Y = 7.6f
    const val FLOOR_HEIGHT = 1.4f

    /** Devuelve las paredes izquierda y derecha estándar de una sala de ancho `16f`. */
    fun standardSideWalls(roomWidth: Float = 16f): List<PlatformDef> = listOf(
        PlatformDef(Rect(0f, 0f, WALL_THICKNESS, FLOOR_Y)),
        PlatformDef(Rect(roomWidth - WALL_THICKNESS, 0f, WALL_THICKNESS, FLOOR_Y)),
    )

    /** Devuelve un suelo sólido continuo de ancho `16f`. */
    fun fullFloor(roomWidth: Float = 16f): PlatformDef =
        PlatformDef(Rect(0f, FLOOR_Y, roomWidth, FLOOR_HEIGHT))

    /** Devuelve una plataforma *one-way* que puede atravesarse saltando desde abajo. */
    fun oneWayPlatform(x: Float, y: Float, w: Float, h: Float = 0.38f): PlatformDef =
        PlatformDef(Rect(x, y, w, h), oneWay = true)
}
