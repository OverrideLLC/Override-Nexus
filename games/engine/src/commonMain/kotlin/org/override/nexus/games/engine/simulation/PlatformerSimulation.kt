package org.override.nexus.games.engine.simulation

import org.override.nexus.games.engine.domain.BoxRuntime
import org.override.nexus.games.engine.domain.BridgeRuntime
import org.override.nexus.games.engine.domain.GameEvent
import org.override.nexus.games.engine.domain.InputState
import org.override.nexus.games.engine.domain.PlayerState
import org.override.nexus.games.engine.domain.SignalEvaluator
import org.override.nexus.games.engine.domain.TriggerRuntime
import org.override.nexus.games.engine.domain.ValueSlotRuntime
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.domain.WorldMetrics

/**
 * Fachada principal del motor de simulación 2D con paso fijo (*fixed timestep* a 60 Hz).
 *
 * Coordina [PhysicsSolver], [TriggerSystem], [ValueSlotSystem] y el puerto [SignalEvaluator]
 * sin conocer reglas concretas de ningún juego ni depender de Compose UI.
 */
class PlatformerSimulation(
    val world: WorldDef,
    private val signalEvaluator: SignalEvaluator,
    private val physicsSolver: PhysicsSolver = PhysicsSolver(),
    private val triggerSystem: TriggerSystem = TriggerSystem(),
    private val valueSlotSystem: ValueSlotSystem = ValueSlotSystem(),
) {
    val player: PlayerState = PlayerState(world.spawn)
    val triggers: List<TriggerRuntime> = world.triggers.map { TriggerRuntime(it) }
    val boxes: List<BoxRuntime> = world.boxes.map { BoxRuntime(it) }
    val bridges: List<BridgeRuntime> = world.bridges.map { BridgeRuntime(it) }
    val slots: List<ValueSlotRuntime> = world.valueSlots.map { ValueSlotRuntime(it) }

    var signals: Map<String, Boolean> = emptyMap()
        private set
    var slotValues: Map<String, Int?> = emptyMap()
        private set
    var isDoorOpen: Boolean = false
        private set
    var doorOpenProgress: Float = 0f
        private set
    var completed: Boolean = false
        private set
    var nearbyPrompt: String? = null
        private set

    private var accumulator: Float = 0f
    private var prevJumpHeld: Boolean = false
    private val externalInputs: MutableMap<String, Boolean> = mutableMapOf()
    private val externalVars: MutableMap<String, Int?> = mutableMapOf()
    private val eventQueue: ArrayDeque<GameEvent> = ArrayDeque()

    init {
        evaluateSignals(emitEvents = false)
        bridges.forEach { it.progress = if (it.isSolid) 1f else 0f }
    }

    /** Extrae y limpia los eventos acumulados desde el último frame. */
    fun drainEvents(): List<GameEvent> {
        if (eventQueue.isEmpty()) return emptyList()
        val out = eventQueue.toList()
        eventQueue.clear()
        return out
    }

    /** Restaura la sala completa a su estado inicial. */
    fun reset() {
        player.resetTo(world.spawn)
        triggers.forEach { it.reset() }
        boxes.forEach { it.reset() }
        slots.forEach { it.reset() }
        signalEvaluator.reset()
        doorOpenProgress = 0f
        completed = false
        nearbyPrompt = null
        accumulator = 0f
        prevJumpHeld = false
        eventQueue.clear()
        evaluateSignals(emitEvents = false)
        bridges.forEach { it.progress = if (it.isSolid) 1f else 0f }
    }

    /**
     * Avanza la simulación acumulando [rawDt] (limitado por [WorldMetrics.MAX_FRAME_DT])
     * y ejecutando tantos pasos fijos de `1/60s` como corresponda.
     */
    fun step(rawDt: Float, input: InputState) {
        accumulator += rawDt.coerceIn(0f, WorldMetrics.MAX_FRAME_DT)

        var pendingJump = input.jumpJustPressed
        var pendingInteract = input.interactJustPressed
        var pendingJumpCut = prevJumpHeld && !input.jumpHeld

        while (accumulator >= WorldMetrics.FIXED_DT) {
            fixedUpdate(
                dt = WorldMetrics.FIXED_DT,
                left = input.left,
                right = input.right,
                jumpJustPressed = pendingJump,
                jumpJustReleased = pendingJumpCut,
                interactJustPressed = pendingInteract,
            )
            pendingJump = false
            pendingJumpCut = false
            pendingInteract = false
            accumulator -= WorldMetrics.FIXED_DT
        }

        prevJumpHeld = input.jumpHeld
    }

    private fun fixedUpdate(
        dt: Float,
        left: Boolean,
        right: Boolean,
        jumpJustPressed: Boolean,
        jumpJustReleased: Boolean,
        interactJustPressed: Boolean,
    ) {
        if (completed) return

        val emit: (GameEvent) -> Unit = { eventQueue.addLast(it) }

        physicsSolver.stepPlayer(
            dt = dt,
            world = world,
            player = player,
            boxes = boxes,
            bridges = bridges,
            isDoorOpen = isDoorOpen,
            left = left,
            right = right,
            jumpJustPressed = jumpJustPressed,
            jumpJustReleased = jumpJustReleased,
            emit = emit,
        )
        physicsSolver.stepBoxes(dt, world, boxes, bridges)

        nearbyPrompt = triggerSystem.update(
            player = player,
            boxes = boxes,
            triggers = triggers,
            interactJustPressed = interactJustPressed,
            emit = emit,
        )
        valueSlotSystem.update(
            boxes = boxes,
            slots = slots,
            emit = emit,
        )
        evaluateSignals(emitEvents = true)

        updateMechanismAnimations(dt)

        if (isDoorOpen && player.bounds.overlaps(world.door.rect)) {
            completed = true
            emit(GameEvent.LevelCompleted)
        }
    }

    private fun updateMechanismAnimations(dt: Float) {
        val doorTarget = if (isDoorOpen) 1f else 0f
        doorOpenProgress += (doorTarget - doorOpenProgress) * (dt * 8f).coerceAtMost(1f)
        for (bridge in bridges) {
            val bridgeTarget = if (bridge.isSolid) 1f else 0f
            bridge.progress += (bridgeTarget - bridge.progress) * (dt * 9f).coerceAtMost(1f)
        }
    }

    private fun evaluateSignals(emitEvents: Boolean) {
        externalInputs.clear()
        for (trigger in triggers) {
            externalInputs[trigger.def.id] = trigger.active
        }
        externalVars.clear()
        for (slot in slots) {
            externalVars[slot.def.variableName] = slot.currentValue
        }
        slotValues = externalVars.toMap()

        val evaluated = signalEvaluator.evaluate(externalInputs, externalVars)
        signals = evaluated

        val newDoorOpen = evaluated[world.door.signalId] == true
        if (emitEvents && newDoorOpen != isDoorOpen) {
            eventQueue.addLast(GameEvent.DoorStateChanged(newDoorOpen))
        }
        isDoorOpen = newDoorOpen

        for (bridge in bridges) {
            val newActive = evaluated[bridge.def.signalId] == true
            if (emitEvents && newActive != bridge.active) {
                eventQueue.addLast(GameEvent.BridgeStateChanged(bridge.def.id, newActive))
            }
            bridge.active = newActive
        }
    }
}
