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
import org.override.nexus.games.logic.model.NotNode
import org.override.nexus.games.logic.model.OrNode
import org.override.nexus.games.logic.model.WireNode
import org.override.nexus.games.logic.model.XorNode

/**
 * Ala 2 · Los Pasillos Oscuros: lógica binaria (encendido / apagado) y memoria básica.
 * Incluye `WIRE`, `NOT`, `OR`, `AND`, `XOR` y `LATCH`.
 */
object Ala2Levels {
    val rooms: List<LevelDef> = listOf(
        roomWire(),
        roomNot(),
        roomOr(),
        roomAnd(),
        roomXor(),
        roomLatch(),
    )

    private fun roomWire(): LevelDef = LevelDef(
        id = "ala2_wire",
        title = "Ala 2 · El Primer Canal",
        subtitle = "La señal se copia tal cual: enciende la palanca A para iluminar la puerta.",
        ruleBadge = "WIRE",
        world = WorldDef(
            spawn = Vec2(1.4f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
            },
            triggers = listOf(
                TriggerDef("a", "A", Rect(5.5f, 6.7f, 0.9f, 0.9f), TriggerKind.LEVER),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "gate_wire"),
        ),
        nodes = listOf(WireNode("gate_wire", "a")),
        gateDisplays = listOf(GateDisplayDef("gate_wire", "WIRE", Vec2(10.0f, 3.0f))),
        wires = listOf(
            WireVisualDef("a", listOf(Vec2(5.95f, 7.1f), Vec2(5.95f, 3.0f), Vec2(9.05f, 3.0f))),
            WireVisualDef("gate_wire", listOf(Vec2(10.95f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )

    private fun roomNot(): LevelDef = LevelDef(
        id = "ala2_not",
        title = "Ala 2 · El Llevacontrarias",
        subtitle = "Siempre hace lo opuesto: apaga la palanca A para abrir la puerta.",
        ruleBadge = "NOT",
        world = WorldDef(
            spawn = Vec2(1.4f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
            },
            triggers = listOf(
                TriggerDef("a", "A", Rect(5.5f, 6.7f, 0.9f, 0.9f), TriggerKind.LEVER, initialActive = true),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "gate_not"),
        ),
        nodes = listOf(NotNode("gate_not", "a")),
        gateDisplays = listOf(GateDisplayDef("gate_not", "NOT", Vec2(10.0f, 3.0f))),
        wires = listOf(
            WireVisualDef("a", listOf(Vec2(5.95f, 7.1f), Vec2(5.95f, 3.0f), Vec2(9.05f, 3.0f))),
            WireVisualDef("gate_not", listOf(Vec2(10.95f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )

    private fun roomOr(): LevelDef = LevelDef(
        id = "ala2_or",
        title = "Ala 2 · El Patio de los Dos Botones",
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

    private fun roomAnd(): LevelDef = LevelDef(
        id = "ala2_and",
        title = "Ala 2 · La Caja y el Puente",
        subtitle = "Empuja la caja sobre A y enciende B al mismo tiempo para abrir el puente y la puerta.",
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
                PushableBoxDef("box1", "A", Rect(2.8f, 6.82f, 0.78f, 0.78f), value = 1),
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

    private fun roomXor(): LevelDef = LevelDef(
        id = "ala2_xor",
        title = "Ala 2 · El Puente Celoso",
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

    private fun roomLatch(): LevelDef = LevelDef(
        id = "ala2_latch",
        title = "Ala 2 · La Cámara del Recuerdo",
        subtitle = "Pisa ON y aléjate: la luz se queda guardada hasta pisar OFF.",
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
}
