package org.override.nexus.games.engine.effects

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Datos mutables de una partícula individual para evitar asignaciones por frame. */
data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val gravity: Float,
) {
    /** Opacidad normalizada `[0, 1]` según la vida restante. */
    val alpha: Float
        get() = (life / maxLife).coerceIn(0f, 1f)
}

/**
 * Emisor ligero de partículas (polvo al saltar/aterrizar y chispas en mecanismos).
 * Mantiene un tope fijo ([maxParticles]) para garantizar un rendimiento constante.
 */
class ParticleSystem(
    private val maxParticles: Int = 120,
) {
    val particles: MutableList<Particle> = ArrayList(maxParticles)

    fun clear() {
        particles.clear()
    }

    /** Emite una pequeña nube de polvo ascendente en `(x, y)`. */
    fun emitDust(x: Float, y: Float, count: Int = 6, color: Color = Color(0xFF94A3B8)) {
        repeat(count) {
            add(
                Particle(
                    x = x + (Random.nextFloat() - 0.5f) * 0.35f,
                    y = y,
                    vx = (Random.nextFloat() - 0.5f) * 3.0f,
                    vy = -(Random.nextFloat() * 1.8f + 0.4f),
                    size = Random.nextFloat() * 0.08f + 0.05f,
                    life = Random.nextFloat() * 0.22f + 0.16f,
                    maxLife = 0.38f,
                    color = color,
                    gravity = 4f,
                ),
            )
        }
    }

    /** Emite un estallido radial de chispas alrededor de `(x, y)`. */
    fun emitSparks(x: Float, y: Float, count: Int = 12, color: Color = Color(0xFFFBBF24)) {
        repeat(count) { i ->
            val angle = (2.0 * PI * i / count).toFloat() + (Random.nextFloat() - 0.5f) * 0.4f
            val speed = Random.nextFloat() * 3.2f + 1.4f
            val lifetime = Random.nextFloat() * 0.25f + 0.22f
            add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    size = Random.nextFloat() * 0.07f + 0.05f,
                    life = lifetime,
                    maxLife = lifetime,
                    color = color,
                    gravity = 6f,
                ),
            )
        }
    }

    /** Avanza la vida y posición de todas las partículas activas. */
    fun update(dt: Float) {
        var i = particles.size - 1
        while (i >= 0) {
            val p = particles[i]
            p.life -= dt
            if (p.life <= 0f) {
                particles.removeAt(i)
            } else {
                p.vy += p.gravity * dt
                p.x += p.vx * dt
                p.y += p.vy * dt
            }
            i--
        }
    }

    private fun add(particle: Particle) {
        if (particles.size >= maxParticles) {
            particles.removeAt(0)
        }
        particles.add(particle)
    }
}
