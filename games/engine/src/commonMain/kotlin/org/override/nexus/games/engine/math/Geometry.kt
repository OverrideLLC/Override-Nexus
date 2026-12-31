package org.override.nexus.games.engine.math

import kotlinx.serialization.Serializable

/**
 * Vector 2D inmutable en coordenadas virtuales del mundo.
 */
@Serializable
data class Vec2(
    val x: Float,
    val y: Float,
)

/**
 * Rectángulo alineado a los ejes (AABB) en coordenadas virtuales del mundo.
 *
 * El origen `(0, 0)` está en la esquina superior izquierda de la sala, con `y`
 * creciendo hacia abajo.
 */
@Serializable
data class Rect(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
) {
    val left: Float get() = x
    val top: Float get() = y
    val right: Float get() = x + w
    val bottom: Float get() = y + h
    val centerX: Float get() = x + w * 0.5f
    val centerY: Float get() = y + h * 0.5f

    /** Devuelve `true` si este rectángulo se solapa estrictamente con [other]. */
    fun overlaps(other: Rect): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top
}
