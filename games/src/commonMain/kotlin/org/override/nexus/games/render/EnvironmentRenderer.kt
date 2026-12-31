package org.override.nexus.games.render

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.engine.domain.PlatformDef
import org.override.nexus.games.engine.render.WorldViewport
import org.override.nexus.games.engine.simulation.PlatformerSimulation
import kotlin.math.min

/**
 * Dibuja los elementos estructurales de la sala: fondo, grilla, plataformas, puentes y puerta.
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

    // Plataformas estáticas y one-way
    for (platform in level.world.platforms) {
        drawPlatform(platform, vp)
    }

    // Puentes activados por señal
    for (bridge in simulation.bridges) {
        val r = bridge.def.rect
        val bx = vp.toX(r.x)
        val by = vp.toY(r.y)
        val bw = r.w * scale
        val bh = r.h * scale
        drawRect(GamePalette.BridgeOff, Offset(bx, by), Size(bw, bh), style = Stroke(width = scale * 0.04f))
        val progress = bridge.progress.coerceIn(0f, 1f)
        if (progress > 0.03f) {
            drawRect(GamePalette.BridgeOn.copy(alpha = progress), Offset(bx, by), Size(bw * progress, bh))
        }
    }

    // Puerta de salida deslizable
    val door = level.world.door.rect
    val dx = vp.toX(door.x)
    val dy = vp.toY(door.y)
    val dw = door.w * scale
    val dh = door.h * scale
    drawRect(
        color = if (simulation.isDoorOpen) GamePalette.DoorOpenGlow.copy(alpha = 0.25f) else GamePalette.DoorInterior,
        topLeft = Offset(dx, dy),
        size = Size(dw, dh),
    )
    val closedFraction = 1f - simulation.doorOpenProgress
    if (closedFraction > 0.02f) {
        drawRect(GamePalette.DoorBody, Offset(dx, dy), Size(dw, dh * closedFraction))
    }
    drawRect(
        color = if (simulation.isDoorOpen) GamePalette.DoorOpenGlow else GamePalette.DoorFrame,
        topLeft = Offset(dx, dy),
        size = Size(dw, dh),
        style = Stroke(width = scale * 0.08f),
    )
}

private fun DrawScope.drawPlatform(platform: PlatformDef, vp: WorldViewport) {
    val scale = vp.scale
    val r = platform.rect
    val px = vp.toX(r.x)
    val py = vp.toY(r.y)
    val pw = r.w * scale
    val ph = r.h * scale

    if (platform.oneWay) {
        drawRoundRect(GamePalette.StoneBody, Offset(px, py), Size(pw, ph), CornerRadius(scale * 0.08f))
        drawRect(GamePalette.OneWayTop, Offset(px, py), Size(pw, min(ph, scale * 0.12f)))
    } else {
        drawRect(GamePalette.StoneBody, Offset(px, py), Size(pw, ph))
        drawRect(GamePalette.StoneTop, Offset(px, py), Size(pw, min(ph, scale * 0.14f)))
    }
}
