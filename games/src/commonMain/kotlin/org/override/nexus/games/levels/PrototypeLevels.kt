package org.override.nexus.games.levels

import org.override.nexus.games.domain.GateDisplayDef
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.domain.WireVisualDef
import org.override.nexus.games.engine.domain.BridgeDef
import org.override.nexus.games.engine.domain.DoorDef
import org.override.nexus.games.engine.domain.PlatformDef
import org.override.nexus.games.engine.domain.PushableBoxDef
import org.override.nexus.games.engine.domain.TriggerDef
import org.override.nexus.games.engine.domain.TriggerKind
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.math.Rect
import org.override.nexus.games.engine.math.Vec2
import org.override.nexus.games.logic.model.AndNode
import org.override.nexus.games.logic.model.LatchNode
import org.override.nexus.games.logic.model.OrNode
import org.override.nexus.games.logic.model.XorNode

/**
 * Catálogo inicial de salas jugables usadas para validar las mecánicas principales
 * del motor y el aprendizaje progresivo de compuertas.
 */
object PrototypeLevels {
    val all: List<LevelDef> = listOf(
        levelOr(),
        levelXor(),
        levelLatch(),
        levelAndBoxBridge(),
    )

    /** Sala 1: enseña `OR` (cualquiera de las dos palancas, o ambas, abre la puerta). */
    private fun levelOr(): LevelDef = LevelDef(
        id = "ala2_or",
        title = "Sala 1 · El Patio de los Dos Botones",
        subtitle = "Con que una palanca (o las dos) se encienda, la puerta se abre.",
        ruleBadge = "OR",
        world = WorldDef(
            spawn = Vec2(1.4f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(7.4f, 5.4f, 3.6f))
                add(RoomBuilders.oneWayPlatform(5.2f, 6.5f, 1.8f, 0.35f))
            },
            triggers = listOf(
                TriggerDef("a", "A", Rect(3.2f, 6.7f, 0.9f, 0.9f), TriggerKind.LEVER),
                TriggerDef("b", "B", Rect(8.9f, 4.5f, 0.9f, 0.9f), TriggerKind.LEVER),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "gate_or"),
        ),
        nodes = listOf(OrNode("gate_or", "a", "b")),
        gateDisplays = listOf(GateDisplayDef("gate_or", "OR", Vec2(11.6f, 3.0f))),
        wires = listOf(
            WireVisualDef("a", listOf(Vec2(3.65f, 7.1f), Vec2(3.65f, 2.75f), Vec2(10.8f, 2.75f))),
            WireVisualDef("b", listOf(Vec2(9.35f, 4.9f), Vec2(9.35f, 3.25f), Vec2(10.8f, 3.25f))),
            WireVisualDef("gate_or", listOf(Vec2(12.4f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )

    /** Sala 2: enseña `XOR` partiendo con ambas encendidas para destacar la diferencia con `OR`. */
    private fun levelXor(): LevelDef = LevelDef(
        id = "ala2_xor",
        title = "Sala 2 · El Puente Celoso",
        subtitle = "Solo abre si una palanca está encendida y la otra apagada. ¡No las dos!",
        ruleBadge = "XOR",
        world = WorldDef(
            spawn = Vec2(1.4f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(6.2f, 5.5f, 4.0f))
                add(RoomBuilders.oneWayPlatform(4.2f, 6.55f, 1.6f, 0.35f))
            },
            triggers = listOf(
                TriggerDef("a", "A", Rect(2.7f, 6.7f, 0.9f, 0.9f), TriggerKind.LEVER, initialActive = true),
                TriggerDef("b", "B", Rect(7.8f, 4.6f, 0.9f, 0.9f), TriggerKind.LEVER, initialActive = true),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "gate_xor"),
        ),
        nodes = listOf(XorNode("gate_xor", "a", "b")),
        gateDisplays = listOf(GateDisplayDef("gate_xor", "XOR", Vec2(11.6f, 3.0f))),
        wires = listOf(
            WireVisualDef("a", listOf(Vec2(3.15f, 7.1f), Vec2(3.15f, 2.75f), Vec2(10.8f, 2.75f))),
            WireVisualDef("b", listOf(Vec2(8.25f, 5.0f), Vec2(8.25f, 3.25f), Vec2(10.8f, 3.25f))),
            WireVisualDef("gate_xor", listOf(Vec2(12.4f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )

    /** Sala 3: enseña `LATCH` mostrando memoria de estado tras soltar la placa `ON`. */
    private fun levelLatch(): LevelDef = LevelDef(
        id = "ala2_latch",
        title = "Sala 3 · La Cámara del Recuerdo",
        subtitle = "Pisa ENCENDER y aléjate: la luz se queda guardada hasta pisar APAGAR.",
        ruleBadge = "LATCH",
        world = WorldDef(
            spawn = Vec2(1.4f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(2.4f, 5.5f, 3.2f))
                add(RoomBuilders.oneWayPlatform(7.4f, 5.5f, 3.2f))
                add(RoomBuilders.oneWayPlatform(5.8f, 6.55f, 1.4f, 0.35f))
            },
            triggers = listOf(
                TriggerDef("set", "ON", Rect(3.3f, 5.28f, 1.4f, 0.22f), TriggerKind.PLATE),
                TriggerDef("reset", "OFF", Rect(8.3f, 5.28f, 1.4f, 0.22f), TriggerKind.PLATE),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "gate_latch"),
        ),
        nodes = listOf(LatchNode("gate_latch", setId = "set", resetId = "reset")),
        gateDisplays = listOf(GateDisplayDef("gate_latch", "LATCH", Vec2(11.6f, 3.0f))),
        wires = listOf(
            WireVisualDef("set", listOf(Vec2(4.0f, 5.28f), Vec2(4.0f, 2.75f), Vec2(10.65f, 2.75f))),
            WireVisualDef("reset", listOf(Vec2(9.0f, 5.28f), Vec2(9.0f, 3.25f), Vec2(10.65f, 3.25f))),
            WireVisualDef("gate_latch", listOf(Vec2(12.55f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )

    /** Sala 4: combina `AND` con caja empujable, placa de presión y puente activable. */
    private fun levelAndBoxBridge(): LevelDef = LevelDef(
        id = "ala2_and_box",
        title = "Sala 4 · La Caja y el Puente",
        subtitle = "Empuja la caja sobre la placa A y enciende la palanca B para abrir el puente y la puerta.",
        ruleBadge = "AND",
        world = WorldDef(
            spawn = Vec2(1.4f, 6.2f),
            platforms = buildList {
                add(PlatformDef(Rect(0f, RoomBuilders.FLOOR_Y, 9.6f, RoomBuilders.FLOOR_HEIGHT)))
                add(PlatformDef(Rect(12.4f, RoomBuilders.FLOOR_Y, 3.6f, RoomBuilders.FLOOR_HEIGHT)))
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(6.2f, 5.6f, 2.8f, 0.35f))
            },
            boxes = listOf(
                PushableBoxDef("box1", "5", Rect(2.8f, 6.82f, 0.78f, 0.78f), value = 5),
            ),
            triggers = listOf(
                TriggerDef("plate_a", "A", Rect(5.0f, 7.38f, 1.3f, 0.22f), TriggerKind.PLATE),
                TriggerDef("lever_b", "B", Rect(7.2f, 4.7f, 0.9f, 0.9f), TriggerKind.LEVER),
            ),
            bridges = listOf(
                BridgeDef("bridge1", Rect(9.6f, RoomBuilders.FLOOR_Y, 2.8f, 0.45f), "gate_and"),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "gate_and"),
        ),
        nodes = listOf(AndNode("gate_and", "plate_a", "lever_b")),
        gateDisplays = listOf(GateDisplayDef("gate_and", "AND", Vec2(11.0f, 3.0f))),
        wires = listOf(
            WireVisualDef("plate_a", listOf(Vec2(5.65f, 7.38f), Vec2(5.65f, 2.75f), Vec2(10.05f, 2.75f))),
            WireVisualDef("lever_b", listOf(Vec2(7.65f, 5.1f), Vec2(7.65f, 3.25f), Vec2(10.05f, 3.25f))),
            WireVisualDef("gate_and", listOf(Vec2(11.95f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
            WireVisualDef("gate_and", listOf(Vec2(11.0f, 3.55f), Vec2(11.0f, 7.6f))),
        ),
    )
}
