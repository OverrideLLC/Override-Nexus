package org.override.nexus.games.engine

import org.override.nexus.games.engine.camera.Camera2D
import org.override.nexus.games.engine.domain.BridgeDef
import org.override.nexus.games.engine.domain.DoorDef
import org.override.nexus.games.engine.domain.GameEvent
import org.override.nexus.games.engine.domain.InputState
import org.override.nexus.games.engine.domain.PlatformDef
import org.override.nexus.games.engine.domain.PushableBoxDef
import org.override.nexus.games.engine.domain.SignalEvaluator
import org.override.nexus.games.engine.domain.TriggerDef
import org.override.nexus.games.engine.domain.TriggerKind
import org.override.nexus.games.engine.domain.ValueSlotDef
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.domain.WorldMetrics
import org.override.nexus.games.engine.math.Rect
import org.override.nexus.games.engine.math.Vec2
import org.override.nexus.games.engine.simulation.PlatformerSimulation
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlatformerSimulationTest {

    private fun simpleEvaluator(rule: (Map<String, Boolean>) -> Boolean) =
        object : SignalEvaluator {
            override fun evaluate(externalInputs: Map<String, Boolean>): Map<String, Boolean> =
                externalInputs + ("gate" to rule(externalInputs))
        }

    @Test
    fun variableJumpHeightCutsJumpWhenReleasedEarly() {
        val world = WorldDef(
            spawn = Vec2(1f, 6.0f),
            platforms = listOf(PlatformDef(Rect(0f, 7f, 16f, 2f))),
            triggers = emptyList(),
            door = DoorDef("exit", Rect(14f, 5f, 1f, 2f), "gate"),
        )

        val simShort = PlatformerSimulation(world, simpleEvaluator { false })
        val simFull = PlatformerSimulation(world, simpleEvaluator { false })

        repeat(20) {
            simShort.step(WorldMetrics.FIXED_DT, InputState())
            simFull.step(WorldMetrics.FIXED_DT, InputState())
        }

        simShort.step(WorldMetrics.FIXED_DT, InputState(jumpHeld = true, jumpJustPressed = true))
        simFull.step(WorldMetrics.FIXED_DT, InputState(jumpHeld = true, jumpJustPressed = true))

        var minYShort = simShort.player.y
        var minYFull = simFull.player.y
        repeat(35) {
            simShort.step(WorldMetrics.FIXED_DT, InputState(jumpHeld = false))
            simFull.step(WorldMetrics.FIXED_DT, InputState(jumpHeld = true))
            if (simShort.player.y < minYShort) minYShort = simShort.player.y
            if (simFull.player.y < minYFull) minYFull = simFull.player.y
        }

        assertTrue(minYFull < minYShort, "Full jump ($minYFull) should reach higher than short hop ($minYShort)")
    }

    @Test
    fun pushingBoxOntoPlateOpensDoorAndEmitsEvents() {
        val world = WorldDef(
            spawn = Vec2(1.0f, 6.0f),
            platforms = listOf(PlatformDef(Rect(0f, 7f, 16f, 2f))),
            boxes = listOf(PushableBoxDef("b1", "5", Rect(2.2f, 6.2f, 0.8f, 0.8f))),
            triggers = listOf(TriggerDef("p", "A", Rect(3.4f, 6.8f, 1.0f, 0.2f), TriggerKind.PLATE)),
            door = DoorDef("exit", Rect(14f, 5f, 1f, 2f), "gate"),
        )
        val sim = PlatformerSimulation(world, simpleEvaluator { it["p"] == true })

        val events = mutableListOf<GameEvent>()
        var steps = 0
        while (!sim.isDoorOpen && steps < 90) {
            sim.step(WorldMetrics.FIXED_DT, InputState(right = true))
            events += sim.drainEvents()
            steps++
        }
        repeat(10) {
            sim.step(WorldMetrics.FIXED_DT, InputState())
            events += sim.drainEvents()
        }

        assertTrue(sim.isDoorOpen, "Box pushed onto plate should open the door")
        assertTrue(events.any { it is GameEvent.BoxMoved })
        assertTrue(events.any { it is GameEvent.PlateChanged && it.active })
        assertTrue(events.any { it is GameEvent.DoorStateChanged && it.open })
    }

    @Test
    fun bridgeBecomesSolidOnlyWhenSignalIsActive() {
        val world = WorldDef(
            spawn = Vec2(1f, 6.0f),
            platforms = listOf(PlatformDef(Rect(0f, 7f, 4f, 2f))),
            triggers = listOf(TriggerDef("l", "A", Rect(1f, 6.1f, 0.9f, 0.9f), TriggerKind.LEVER)),
            bridges = listOf(BridgeDef("br", Rect(4f, 7f, 4f, 0.5f), "gate")),
            door = DoorDef("exit", Rect(14f, 5f, 1f, 2f), "gate"),
        )
        val sim = PlatformerSimulation(world, simpleEvaluator { it["l"] == true })

        assertFalse(sim.bridges.first().isSolid)
        sim.step(WorldMetrics.FIXED_DT, InputState(interactJustPressed = true))
        assertTrue(sim.bridges.first().isSolid)
    }

    @Test
    fun cameraClampsToWorldAndShakesThenSettles() {
        val camera = Camera2D(viewWidth = 16f, viewHeight = 9f)
        camera.snapTo(targetX = 0f, targetY = 0f, worldWidth = 24f, worldHeight = 9f)
        assertEquals(0f, camera.x)
        assertEquals(0f, camera.y)

        camera.snapTo(targetX = 24f, targetY = 4.5f, worldWidth = 24f, worldHeight = 9f)
        assertEquals(8f, camera.x)

        camera.shake(intensity = 0.2f, duration = 0.1f)
        camera.update(0.02f, targetX = 24f, targetY = 4.5f, worldWidth = 24f, worldHeight = 9f)
        assertTrue(camera.shakeOffsetX != 0f || camera.shakeOffsetY != 0f)

        repeat(20) {
            camera.update(0.02f, targetX = 24f, targetY = 4.5f, worldWidth = 24f, worldHeight = 9f)
        }
        assertEquals(0f, camera.shakeOffsetX)
        assertEquals(0f, camera.shakeOffsetY)
    }

    @Test
    fun valueSlotUpdatesVariableAndOpensDoorOnMatch() {
        val world = WorldDef(
            spawn = Vec2(1.0f, 6.0f),
            platforms = listOf(PlatformDef(Rect(0f, 7f, 16f, 2f))),
            boxes = listOf(PushableBoxDef("b5", "5", Rect(2.2f, 6.2f, 0.8f, 0.8f), value = 5)),
            triggers = emptyList(),
            valueSlots = listOf(ValueSlotDef("scale", "peso", "peso", Rect(3.4f, 6.76f, 1.4f, 0.24f))),
            door = DoorDef("exit", Rect(14f, 5f, 1f, 2f), "ok"),
        )
        val evaluator = object : SignalEvaluator {
            override fun evaluate(externalInputs: Map<String, Boolean>): Map<String, Boolean> =
                externalInputs

            override fun evaluate(
                externalInputs: Map<String, Boolean>,
                externalVars: Map<String, Int?>,
            ): Map<String, Boolean> {
                val peso = externalVars["peso"] ?: return mapOf("ok" to false)
                return mapOf("ok" to (peso >= 5))
            }
        }
        val sim = PlatformerSimulation(world, evaluator)
        assertFalse(sim.isDoorOpen)

        val events = mutableListOf<GameEvent>()
        var steps = 0
        while (!sim.isDoorOpen && steps < 90) {
            sim.step(WorldMetrics.FIXED_DT, InputState(right = true))
            events += sim.drainEvents()
            steps++
        }

        assertTrue(sim.isDoorOpen)
        assertEquals(5, sim.slotValues["peso"])
        assertTrue(events.any { it is GameEvent.SlotValueChanged && it.value == 5 && it.variableName == "peso" })
    }

    @Test
    fun worldDefRoundTripsThroughJson() {
        val original = WorldDef(
            spawn = Vec2(1f, 6f),
            platforms = listOf(PlatformDef(Rect(0f, 7f, 16f, 2f), oneWay = true)),
            triggers = listOf(TriggerDef("a", "A", Rect(2f, 6f, 1f, 1f), TriggerKind.LEVER)),
            boxes = listOf(PushableBoxDef("box", "5", Rect(4f, 6f, 0.8f, 0.8f), value = 5)),
            bridges = listOf(BridgeDef("br", Rect(8f, 7f, 2f, 0.4f), "gate")),
            valueSlots = listOf(ValueSlotDef("s1", "peso", "peso", Rect(6f, 6.76f, 1.4f, 0.24f), defaultValue = 0)),
            door = DoorDef("exit", Rect(14f, 5f, 1f, 2f), "gate"),
            worldWidth = 20f,
            worldHeight = 9f,
        )
        val encoded = Json.encodeToString(original)
        val decoded = Json.decodeFromString<WorldDef>(encoded)
        assertEquals(original, decoded)
    }
}
