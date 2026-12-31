package org.override.nexus.games.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.override.nexus.games.engine.domain.TriggerKind
import org.override.nexus.games.engine.effects.ParticleSystem
import org.override.nexus.games.engine.render.WorldViewport
import org.override.nexus.games.engine.simulation.PlatformerSimulation

/**
 * Dibuja las entidades dinámicas: palancas, placas, cajas empujables, jugador y partículas.
 */
internal fun DrawScope.drawEntitiesLayer(
    simulation: PlatformerSimulation,
    particles: ParticleSystem,
    vp: WorldViewport,
    textMeasurer: TextMeasurer,
) {
    val scale = vp.scale

    // Activadores (palancas y placas)
    for (trigger in simulation.triggers) {
        val r = trigger.def.rect
        val tx = vp.toX(r.x)
        val ty = vp.toY(r.y)
        val tw = r.w * scale
        val th = r.h * scale
        when (trigger.def.kind) {
            TriggerKind.LEVER -> {
                val baseH = th * 0.28f
                drawRoundRect(
                    color = GamePalette.StoneTop,
                    topLeft = Offset(tx + tw * 0.1f, ty + th - baseH),
                    size = Size(tw * 0.8f, baseH),
                    cornerRadius = CornerRadius(scale * 0.06f),
                )
                val pivot = Offset(tx + tw * 0.5f, ty + th - baseH)
                val tipX = if (trigger.active) tx + tw * 0.85f else tx + tw * 0.15f
                val tipY = ty + th * 0.22f
                val handleColor = if (trigger.active) GamePalette.LeverOn else GamePalette.LeverOff
                drawLine(handleColor, pivot, Offset(tipX, tipY), strokeWidth = scale * 0.1f, cap = StrokeCap.Round)
                drawCircle(handleColor, radius = scale * 0.14f, center = Offset(tipX, tipY))
                if (trigger.playerNearby) {
                    drawCircle(
                        color = GamePalette.WireOn,
                        radius = scale * 0.21f,
                        center = Offset(tipX, tipY),
                        style = Stroke(width = scale * 0.04f),
                    )
                }
                drawCenteredLabel(
                    textMeasurer = textMeasurer,
                    text = trigger.def.label,
                    center = Offset(tx + tw * 0.5f, ty - scale * 0.24f),
                    color = if (trigger.active) GamePalette.WireOn else GamePalette.LabelText,
                    fontSizeSp = (scale * 0.28f).coerceIn(10f, 18f),
                )
            }

            TriggerKind.PLATE -> {
                val baseColor = when (trigger.def.id) {
                    "set" -> GamePalette.PlateSet
                    "reset" -> GamePalette.PlateReset
                    else -> GamePalette.PlateNeutral
                }
                val pressOffset = if (trigger.active) th * 0.35f else 0f
                drawRoundRect(
                    color = if (trigger.active) baseColor else baseColor.copy(alpha = 0.72f),
                    topLeft = Offset(tx, ty + pressOffset),
                    size = Size(tw, th - pressOffset),
                    cornerRadius = CornerRadius(scale * 0.05f),
                )
                drawCenteredLabel(
                    textMeasurer = textMeasurer,
                    text = trigger.def.label,
                    center = Offset(tx + tw * 0.5f, ty - scale * 0.36f),
                    color = baseColor,
                    fontSizeSp = (scale * 0.26f).coerceIn(10f, 18f),
                )
            }
        }
    }

    // Ranuras de variable / básculas
    for (slot in simulation.slots) {
        val r = slot.def.rect
        val sx = vp.toX(r.x)
        val sy = vp.toY(r.y)
        val sw = r.w * scale
        val sh = r.h * scale
        val borderColor = if (slot.hasBox) GamePalette.SlotActive else GamePalette.SlotIdle
        drawRoundRect(
            color = borderColor.copy(alpha = if (slot.hasBox) 0.4f else 0.25f),
            topLeft = Offset(sx, sy),
            size = Size(sw, sh),
            cornerRadius = CornerRadius(scale * 0.05f),
        )
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(sx, sy),
            size = Size(sw, sh),
            cornerRadius = CornerRadius(scale * 0.05f),
            style = Stroke(width = scale * 0.045f),
        )
        val valueText = slot.currentValue?.toString() ?: "?"
        drawCenteredLabel(
            textMeasurer = textMeasurer,
            text = "${slot.def.label} = $valueText",
            center = Offset(sx + sw * 0.5f, sy - scale * 1.42f),
            color = if (slot.hasBox) GamePalette.SlotActive else GamePalette.LabelText,
            fontSizeSp = (scale * 0.24f).coerceIn(10f, 16f),
        )
    }

    // Cajas empujables
    for (box in simulation.boxes) {
        val bx = vp.toX(box.x)
        val by = vp.toY(box.y)
        val bw = box.def.rect.w * scale
        val bh = box.def.rect.h * scale
        drawRoundRect(GamePalette.BoxBody, Offset(bx, by), Size(bw, bh), CornerRadius(scale * 0.1f))
        drawRoundRect(
            color = GamePalette.BoxBorder,
            topLeft = Offset(bx, by),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(scale * 0.1f),
            style = Stroke(width = scale * 0.055f),
        )
        drawCenteredLabel(
            textMeasurer = textMeasurer,
            text = box.def.label,
            center = Offset(bx + bw * 0.5f, by + bh * 0.5f),
            color = GamePalette.LabelText,
            fontSizeSp = (scale * 0.32f).coerceIn(11f, 22f),
        )
    }

    // Jugador (pequeño autómata con antena luminosa hasta integrar hojas de sprites)
    val p = simulation.player
    val px = vp.toX(p.x)
    val py = vp.toY(p.y)
    val pw = p.width * scale
    val ph = p.height * scale
    // Antena superior
    val antennaX = px + pw * 0.5f
    drawLine(Color(0xFF7DD3FC), Offset(antennaX, py), Offset(antennaX, py - scale * 0.16f), strokeWidth = scale * 0.05f, cap = StrokeCap.Round)
    drawCircle(GamePalette.WireOn, radius = scale * 0.065f, center = Offset(antennaX, py - scale * 0.19f))
    // Cuerpo con borde sutil
    drawRoundRect(GamePalette.PlayerBody, Offset(px, py), Size(pw, ph), CornerRadius(scale * 0.16f))
    drawRoundRect(Color(0xFF7DD3FC), Offset(px, py), Size(pw, ph), CornerRadius(scale * 0.16f), style = Stroke(width = scale * 0.04f))
    val eyeOffsetX = if (p.facingRight) pw * 0.54f else pw * 0.18f
    drawRoundRect(
        color = GamePalette.PlayerVisor,
        topLeft = Offset(px + eyeOffsetX, py + ph * 0.22f),
        size = Size(pw * 0.28f, ph * 0.2f),
        cornerRadius = CornerRadius(scale * 0.06f),
    )
    // Brillo pequeño en el visor
    drawCircle(
        color = Color(0xFF7DD3FC),
        radius = scale * 0.032f,
        center = Offset(px + eyeOffsetX + pw * (if (p.facingRight) 0.18f else 0.10f), py + ph * 0.3f),
    )

    // Partículas activas
    for (particle in particles.particles) {
        drawCircle(
            color = particle.color.copy(alpha = particle.alpha),
            radius = particle.size * scale,
            center = Offset(vp.toX(particle.x), vp.toY(particle.y)),
        )
    }
}

/** Utilidad compartida para centrar etiquetas de texto dentro del canvas. */
internal fun DrawScope.drawCenteredLabel(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    color: Color,
    fontSizeSp: Float,
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Bold,
        ),
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            x = center.x - result.size.width * 0.5f,
            y = center.y - result.size.height * 0.5f,
        ),
    )
}
