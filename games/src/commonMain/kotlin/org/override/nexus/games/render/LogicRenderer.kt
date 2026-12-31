package org.override.nexus.games.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.engine.render.WorldViewport

/**
 * Dibuja los canales de luz (cables lógicos) y las placas de compuertas con su estado actual.
 */
internal fun DrawScope.drawLogicLayer(
    level: LevelDef,
    signals: Map<String, Boolean>,
    slotValues: Map<String, Int?>,
    vp: WorldViewport,
    wirePath: Path,
    textMeasurer: TextMeasurer,
) {
    val scale = vp.scale

    for (wire in level.wires) {
        if (wire.points.size < 2) continue
        val isLit = signals[wire.sourceId] == true
        wirePath.reset()
        wirePath.moveTo(vp.toX(wire.points.first().x), vp.toY(wire.points.first().y))
        for (i in 1 until wire.points.size) {
            wirePath.lineTo(vp.toX(wire.points[i].x), vp.toY(wire.points[i].y))
        }
        if (isLit) {
            drawPath(
                path = wirePath,
                color = GamePalette.WireGlow,
                style = Stroke(width = scale * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        drawPath(
            path = wirePath,
            color = if (isLit) GamePalette.WireOn else GamePalette.WireOff,
            style = Stroke(width = scale * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    for (gate in level.gateDisplays) {
        val isLit = signals[gate.nodeId] == true
        val gw = 1.9f * scale
        val gh = 1.05f * scale
        val gx = vp.toX(gate.pos.x) - gw * 0.5f
        val gy = vp.toY(gate.pos.y) - gh * 0.5f
        drawRoundRect(
            color = if (isLit) GamePalette.GateBodyOn else GamePalette.GateBodyOff,
            topLeft = Offset(gx, gy),
            size = Size(gw, gh),
            cornerRadius = CornerRadius(scale * 0.18f),
        )
        drawRoundRect(
            color = if (isLit) GamePalette.WireOn else GamePalette.StoneTop,
            topLeft = Offset(gx, gy),
            size = Size(gw, gh),
            cornerRadius = CornerRadius(scale * 0.18f),
            style = Stroke(width = scale * 0.06f),
        )
        drawCenteredLabel(
            textMeasurer = textMeasurer,
            text = gate.label,
            center = Offset(vp.toX(gate.pos.x), vp.toY(gate.pos.y)),
            color = if (isLit) GamePalette.WireOn else GamePalette.LabelText,
            fontSizeSp = (scale * 0.34f).coerceIn(11f, 24f),
        )
    }

    // Placas de comparación en vivo (ej. "5 >= 5" o "— >= 5")
    for (compare in level.compareDisplays) {
        val isLit = signals[compare.nodeId] == true
        val currentText = slotValues[compare.variableName]?.toString() ?: "—"
        val label = "$currentText ${compare.opSymbol} ${compare.threshold}"
        val cw = 2.6f * scale
        val ch = 1.05f * scale
        val cx = vp.toX(compare.pos.x) - cw * 0.5f
        val cy = vp.toY(compare.pos.y) - ch * 0.5f

        drawRoundRect(
            color = if (isLit) GamePalette.GateBodyOn else GamePalette.GateBodyOff,
            topLeft = Offset(cx, cy),
            size = Size(cw, ch),
            cornerRadius = CornerRadius(scale * 0.18f),
        )
        drawRoundRect(
            color = if (isLit) GamePalette.WireOn else GamePalette.StoneTop,
            topLeft = Offset(cx, cy),
            size = Size(cw, ch),
            cornerRadius = CornerRadius(scale * 0.18f),
            style = Stroke(width = scale * 0.06f),
        )
        drawCenteredLabel(
            textMeasurer = textMeasurer,
            text = label,
            center = Offset(vp.toX(compare.pos.x), vp.toY(compare.pos.y)),
            color = if (isLit) GamePalette.WireOn else GamePalette.LabelText,
            fontSizeSp = (scale * 0.32f).coerceIn(11f, 22f),
        )
    }
}
