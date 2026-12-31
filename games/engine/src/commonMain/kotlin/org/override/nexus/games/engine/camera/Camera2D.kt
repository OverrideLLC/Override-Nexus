package org.override.nexus.games.engine.camera

import org.override.nexus.games.engine.domain.WorldMetrics
import kotlin.math.sin

/**
 * Cámara 2D con seguimiento suave limitado a los bordes del mundo y soporte
 * para impulsos breves de *screen shake*.
 */
class Camera2D(
    val viewWidth: Float = WorldMetrics.DEFAULT_WORLD_WIDTH,
    val viewHeight: Float = WorldMetrics.DEFAULT_WORLD_HEIGHT,
) {
    var x: Float = 0f
        private set
    var y: Float = 0f
        private set
    var shakeOffsetX: Float = 0f
        private set
    var shakeOffsetY: Float = 0f
        private set

    private var shakeTimeRemaining: Float = 0f
    private var shakeDuration: Float = 0f
    private var shakeIntensity: Float = 0f
    private var elapsed: Float = 0f

    /** Coloca la cámara inmediatamente sobre el objetivo (sin interpolación). */
    fun snapTo(targetX: Float, targetY: Float, worldWidth: Float, worldHeight: Float) {
        x = clampAxis(targetX - viewWidth * 0.5f, viewWidth, worldWidth)
        y = clampAxis(targetY - viewHeight * 0.5f, viewHeight, worldHeight)
    }

    /** Inicia una sacudida decreciente durante [duration] segundos. */
    fun shake(intensity: Float = 0.14f, duration: Float = 0.18f) {
        shakeIntensity = intensity
        shakeDuration = duration.coerceAtLeast(0.01f)
        shakeTimeRemaining = shakeDuration
    }

    /** Actualiza el seguimiento suave y el decaimiento del *screen shake*. */
    fun update(
        dt: Float,
        targetX: Float,
        targetY: Float,
        worldWidth: Float,
        worldHeight: Float,
        smoothing: Float = 8f,
    ) {
        elapsed += dt
        val desiredX = clampAxis(targetX - viewWidth * 0.5f, viewWidth, worldWidth)
        val desiredY = clampAxis(targetY - viewHeight * 0.5f, viewHeight, worldHeight)
        val factor = (dt * smoothing).coerceIn(0f, 1f)
        x += (desiredX - x) * factor
        y += (desiredY - y) * factor

        if (shakeTimeRemaining > 0f) {
            shakeTimeRemaining = (shakeTimeRemaining - dt).coerceAtLeast(0f)
            val falloff = shakeTimeRemaining / shakeDuration
            shakeOffsetX = sin(elapsed * 73f) * shakeIntensity * falloff
            shakeOffsetY = sin(elapsed * 97f) * shakeIntensity * falloff
        } else {
            shakeOffsetX = 0f
            shakeOffsetY = 0f
        }
    }

    private fun clampAxis(desired: Float, viewSize: Float, worldSize: Float): Float {
        if (worldSize <= viewSize) return 0f
        return desired.coerceIn(0f, worldSize - viewSize)
    }
}
