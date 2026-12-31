package org.override.nexus.games.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.rememberTextMeasurer
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.engine.camera.Camera2D
import org.override.nexus.games.engine.effects.ParticleSystem
import org.override.nexus.games.engine.render.WorldViewport
import org.override.nexus.games.engine.simulation.PlatformerSimulation

/**
 * Superficie principal de renderizado del juego.
 *
 * Delega cada capa visual en su propio renderizador (`drawLogicLayer`,
 * `drawEnvironmentLayer`, `drawEntitiesLayer`) para mantener el código legible.
 */
@Composable
fun GameCanvas(
    level: LevelDef,
    simulation: PlatformerSimulation,
    camera: Camera2D,
    particles: ParticleSystem,
    frameTick: () -> Long,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val wirePath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(GamePalette.Background),
    ) {
        // Leer frameTick aquí invalida únicamente la fase de dibujo a 60 fps.
        if (frameTick() < 0L) return@Canvas

        val viewport = WorldViewport(
            canvasSize = size,
            worldWidth = camera.viewWidth,
            worldHeight = camera.viewHeight,
            cameraX = camera.x + camera.shakeOffsetX,
            cameraY = camera.y + camera.shakeOffsetY,
        )

        drawEnvironmentLayer(level, simulation, viewport)
        drawLogicLayer(level, simulation.signals, simulation.slotValues, viewport, wirePath, textMeasurer)
        drawEntitiesLayer(simulation, particles, viewport, textMeasurer)
    }
}
