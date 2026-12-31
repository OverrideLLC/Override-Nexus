package org.override.nexus.games.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import org.override.nexus.games.domain.asEvaluator
import org.override.nexus.games.engine.camera.Camera2D
import org.override.nexus.games.engine.domain.WorldMetrics
import org.override.nexus.games.engine.effects.ParticleSystem
import org.override.nexus.games.engine.input.GameInputController
import org.override.nexus.games.engine.input.platformerKeyboardInput
import org.override.nexus.games.engine.simulation.PlatformerSimulation
import org.override.nexus.games.engine.ui.TouchGameControls
import org.override.nexus.games.presentation.components.GameHud
import org.override.nexus.games.presentation.components.InteractionPrompt
import org.override.nexus.games.presentation.components.LevelCompleteOverlay
import org.override.nexus.games.render.GameCanvas
import org.override.nexus.games.render.GamePalette
import org.override.nexus.shared.storage.rememberProgressStore
import org.koin.compose.viewmodel.koinViewModel

/**
 * Pantalla principal del juego *Override Nexus*.
 *
 * Conecta el bucle `withFrameNanos` con [PlatformerSimulation], [Camera2D],
 * [ParticleSystem] y [GameInputController], delegando la interfaz en componentes pequeños.
 */
@Composable
fun GameScreen(
    initialLevelIndex: Int = 0,
    onBack: () -> Unit,
    viewModel: GameViewModel = koinViewModel(),
) {
    LaunchedEffect(initialLevelIndex) {
        viewModel.selectLevel(initialLevelIndex)
    }

    val uiState by viewModel.uiState.collectAsState()
    val level = uiState.currentLevel
    val progressStore = rememberProgressStore()
    var soundEnabled by remember { mutableStateOf(true) }
    val feedback = rememberGameFeedback(soundEnabled = { soundEnabled })

    val simulation = remember(uiState.levelIndex) {
        PlatformerSimulation(
            world = level.world,
            signalEvaluator = level.createSignalGraph().asEvaluator(level.initialVars),
        )
    }
    val inputController = remember { GameInputController() }
    val camera = remember(uiState.levelIndex) {
        Camera2D().apply {
            snapTo(
                targetX = level.world.spawn.x,
                targetY = level.world.spawn.y,
                worldWidth = level.world.worldWidth,
                worldHeight = level.world.worldHeight,
            )
        }
    }
    val particles = remember(uiState.levelIndex) { ParticleSystem() }
    var frameTick by remember { mutableLongStateOf(0L) }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    LaunchedEffect(simulation) {
        inputController.clear()
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastFrameNanos == 0L) {
                    WorldMetrics.FIXED_DT
                } else {
                    ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                        .coerceIn(0f, WorldMetrics.MAX_FRAME_DT)
                }
                lastFrameNanos = frameNanos

                simulation.step(rawDt = dt, input = inputController.consumeInput())
                handleGameEvents(
                    events = simulation.drainEvents(),
                    level = level,
                    simulation = simulation,
                    camera = camera,
                    particles = particles,
                    feedback = feedback,
                    onLevelCompleted = {
                        progressStore.markCompleted(level.id)
                        viewModel.onLevelCompleted()
                    },
                )

                particles.update(dt)
                camera.update(
                    dt = dt,
                    targetX = simulation.player.bounds.centerX,
                    targetY = simulation.player.bounds.centerY,
                    worldWidth = level.world.worldWidth,
                    worldHeight = level.world.worldHeight,
                )

                viewModel.onNearbyPromptChanged(simulation.nearbyPrompt)
                frameTick++
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GamePalette.Background)
            .focusRequester(focusRequester)
            .focusable()
            .platformerKeyboardInput(inputController),
    ) {
        GameCanvas(
            level = level,
            simulation = simulation,
            camera = camera,
            particles = particles,
            frameTick = { frameTick },
            modifier = Modifier.fillMaxSize(),
        )

        GameHud(
            title = level.title,
            subtitle = level.subtitle,
            ruleBadge = level.ruleBadge,
            soundEnabled = soundEnabled,
            onToggleSound = { soundEnabled = !soundEnabled },
            onRestart = {
                simulation.reset()
                particles.clear()
                viewModel.restartLevel()
            },
            onBack = onBack,
        )

        uiState.nearbyPrompt?.let { prompt ->
            if (!uiState.levelCompleted) {
                InteractionPrompt(
                    text = prompt,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        if (!uiState.levelCompleted) {
            TouchGameControls(
                onLeftChanged = inputController::setTouchLeft,
                onRightChanged = inputController::setTouchRight,
                onJumpChanged = inputController::setTouchJump,
                onInteractPressed = inputController::queueInteract,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding(),
            )
        } else {
            LevelCompleteOverlay(
                ruleBadge = level.ruleBadge,
                totalLevels = uiState.totalLevels,
                allCompleted = uiState.allCompleted,
                onContinue = viewModel::nextLevel,
            )
        }
    }
}
