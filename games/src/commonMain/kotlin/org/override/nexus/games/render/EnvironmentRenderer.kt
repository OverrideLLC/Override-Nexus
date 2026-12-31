package org.override.nexus.games.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.engine.domain.PlatformDef
import org.override.nexus.games.engine.render.WorldViewport
import org.override.nexus.games.engine.simulation.PlatformerSimulation
import kotlin.math.floor
import kotlin.math.min

/**
 * Dibuja los elementos estructurales de la sala con acabado de bloques (*tiles*):
 * fondo, grilla, plataformas biseladas con juntas de piedra, puentes y puerta.
 */
internal fun DrawScope.drawEnvironmentLayer(
    level: LevelDef,
    simulation: PlatformerSimulation,
    vp: WorldViewport,
) {
    val scale = vp.scale

    // Fondo y grilla de piedra
    drawRect(
        color = GamePalette.RoomWall,
        topLeft = Offset(vp.toX(0f), vp.toY(0f)),
        size = Size(level.world.worldWidth * scale, level.world.worldHeight * scale),
    )
    for (gx in 1 until level.world.worldWidth.toInt()) {
        val px = vp.toX(gx.toFloat())
        drawLine(GamePalette.GridLine, Offset(px, vp.toY(0f)), Offset(px, vp.toY(level.world.worldHeight)), 1f)
    }
    for (gy in 1 until level.world.worldHeight.toInt()) {
        val py = vp.toY(gy.toFloat())
        drawLine(GamePalette.GridLine, Offset(vp.toX(0f), py), Offset(vp.toX(level.world.worldWidth), py), 1f)
    }

    // Plataformas estáticas y one-way con detalle de bloques
    for (platform in level.world.platforms) {
        drawPlatformTiles(platform, vp)
    }

    // Puentes activados por señal con segmentos y remaches
    for (bridge in simulation.bridges) {
        val r = bridge.def.rect
        val bx = vp.toX(r.x)
        val by = vp.toY(r.y)
        val bw = r.w * scale
        val bh = r.h * scale
        drawRect(GamePalette.BridgeOff, Offset(bx, by), Size(bw, bh), style = Stroke(width = scale * 0.04f))
        val progress = bridge.progress.coerceIn(0f, 1f)
        if (progress > 0.03f) {
            val activeW = bw * progress
            drawRect(GamePalette.BridgeOn.copy(alpha = progress), Offset(bx, by), Size(activeW, bh))
            drawRect(Color(0xFFFDE68A).copy(alpha = progress), Offset(bx, by), Size(activeW, bh * 0.25f))
            // Segmentos del puente
            var segX = bx + scale * 0.5f
            while (segX < bx + activeW - scale * 0.1f) {
                drawLine(Color(0xFF92400E).copy(alpha = progress), Offset(segX, by), Offset(segX, by + bh), 2f)
                segX += scale * 0.5f
            }
        }
    }

    // Puerta de salida deslizable con halo cuando está abierta
    val door = level.world.door.rect
    val dx = vp.toX(door.x)
    val dy = vp.toY(door.y)
    val dw = door.w * scale
    val dh = door.h * scale
    if (simulation.isDoorOpen) {
        drawRoundRect(
            color = GamePalette.DoorOpenGlow.copy(alpha = 0.20f),
            topLeft = Offset(dx - scale * 0.16f, dy - scale * 0.16f),
            size = Size(dw + scale * 0.32f, dh + scale * 0.32f),
            cornerRadius = CornerRadius(scale * 0.14f),
        )
    }
    drawRect(
        color = if (simulation.isDoorOpen) GamePalette.DoorOpenGlow.copy(alpha = 0.28f) else GamePalette.DoorInterior,
        topLeft = Offset(dx, dy),
        size = Size(dw, dh),
    )
    val closedFraction = 1f - simulation.doorOpenProgress
    if (closedFraction > 0.02f) {
        val panelH = dh * closedFraction
        drawRect(GamePalette.DoorBody, Offset(dx, dy), Size(dw, panelH))
        // Franjas decorativas de puerta blindada
        drawLine(Color(0xFFA78BFA), Offset(dx + dw * 0.2f, dy + panelH * 0.5f), Offset(dx + dw * 0.8f, dy + panelH * 0.5f), scale * 0.05f)
    }
    drawRect(
        color = if (simulation.isDoorOpen) GamePalette.DoorOpenGlow else GamePalette.DoorFrame,
        topLeft = Offset(dx, dy),
        size = Size(dw, dh),
        style = Stroke(width = scale * 0.08f),
    )
}

private fun DrawScope.drawPlatformTiles(platform: PlatformDef, vp: WorldViewport) {
    val scale = vp.scale
    val r = platform.rect
    val px = vp.toX(r.x)
    val py = vp.toY(r.y)
    val pw = r.w * scale
    val ph = r.h * scale

    if (platform.oneWay) {
        drawRoundRect(GamePalette.StoneBody, Offset(px, py), Size(pw, ph), CornerRadius(scale * 0.08f))
        drawRect(GamePalette.OneWayTop, Offset(px, py), Size(pw, min(ph, scale * 0.12f)))
        // Remaches metálicos en los extremos de la plataforma one-way
        val rivetY = py + ph * 0.58f
        val rivetR = scale * 0.045f
        if (pw > scale * 0.6f) {
            drawCircle(Color(0xFFCBD5E1), rivetR, Offset(px + scale * 0.2f, rivetY))
            drawCircle(Color(0xFFCBD5E1), rivetR, Offset(px + pw - scale * 0.2f, rivetY))
        }
    } else {
        drawRect(GamePalette.StoneBody, Offset(px, py), Size(pw, ph))
        // Juntas horizontales y verticales de piedra
        val tileStep = scale
        val seamColor = Color(0xFF1E293B)
        var ty = py + tileStep
        var row = 0
        while (ty < py + ph - 2f) {
            drawLine(seamColor, Offset(px, ty), Offset(px + pw, ty), strokeWidth = 2f)
            ty += tileStep
            row++
        }
        val cols = floor(r.w).toInt().coerceAtLeast(1)
        for (c in 1 until cols) {
            val sx = px + c * tileStep
            drawLine(seamColor, Offset(sx, py), Offset(sx, py + ph), strokeWidth = 2f)
        }
        drawRect(GamePalette.StoneTop, Offset(px, py), Size(pw, min(ph, scale * 0.14f)))
    }
}
