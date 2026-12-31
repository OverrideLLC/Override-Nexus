package org.override.nexus.games.engine.render

import androidx.compose.ui.geometry.Size
import org.override.nexus.games.engine.domain.WorldMetrics
import kotlin.math.min

/**
 * Proyecta coordenadas virtuales del mundo (por defecto `16×9`) a píxeles de pantalla
 * manteniendo la relación de aspecto mediante *letterbox* y aplicando desplazamiento de cámara.
 */
class WorldViewport(
    canvasSize: Size,
    worldWidth: Float = WorldMetrics.DEFAULT_WORLD_WIDTH,
    worldHeight: Float = WorldMetrics.DEFAULT_WORLD_HEIGHT,
    private val cameraX: Float = 0f,
    private val cameraY: Float = 0f,
) {
    /** Píxeles por unidad virtual. */
    val scale: Float = min(canvasSize.width / worldWidth, canvasSize.height / worldHeight)
    val pixelWidth: Float = worldWidth * scale
    val pixelHeight: Float = worldHeight * scale
    val originX: Float = (canvasSize.width - pixelWidth) * 0.5f
    val originY: Float = (canvasSize.height - pixelHeight) * 0.5f

    /** Convierte una coordenada X del mundo virtual a píxeles en el canvas. */
    fun toX(worldX: Float): Float = originX + (worldX - cameraX) * scale

    /** Convierte una coordenada Y del mundo virtual a píxeles en el canvas. */
    fun toY(worldY: Float): Float = originY + (worldY - cameraY) * scale
}
