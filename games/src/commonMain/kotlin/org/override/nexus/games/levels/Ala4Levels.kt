package org.override.nexus.games.levels

import org.override.nexus.games.domain.CompareDisplayDef
import org.override.nexus.games.domain.GateDisplayDef
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.domain.WireVisualDef
import org.override.nexus.games.engine.domain.BridgeDef
import org.override.nexus.games.engine.domain.DoorDef
import org.override.nexus.games.engine.domain.PlatformDef
import org.override.nexus.games.engine.domain.PushableBoxDef
import org.override.nexus.games.engine.domain.TriggerDef
import org.override.nexus.games.engine.domain.TriggerKind
import org.override.nexus.games.engine.domain.ValueSlotDef
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.math.Rect
import org.override.nexus.games.engine.math.Vec2
import org.override.nexus.games.logic.model.AndNode
import org.override.nexus.games.logic.model.CompareNode
import org.override.nexus.games.logic.model.ComparisonOp
import org.override.nexus.games.logic.model.OrNode

/**
 * Ala 4 · La Torre del Corazón: reglas compuestas que conectan comparaciones
 * del Ala 3 con compuertas lógicas del Ala 2 (`&&` y `||`).
 */
object Ala4Levels {
    val rooms: List<LevelDef> = listOf(
        roomCompoundAnd(),
        roomCompoundOr(),
    )

    /** Sala 14: `(peso >= 5) && llave` para activar el puente y la puerta. */
    private fun roomCompoundAnd(): LevelDef = LevelDef(
        id = "ala4_and_compound",
        title = "Ala 4 · La Antesala del Pacto",
        subtitle = "Se necesitan DOS cosas: peso >= 5 Y la palanca Llave encendida.",
        ruleBadge = "&&",
        world = WorldDef(
            spawn = Vec2(0.9f, 6.2f),
            platforms = buildList {
                add(PlatformDef(Rect(0f, RoomBuilders.FLOOR_Y, 9.6f, RoomBuilders.FLOOR_HEIGHT)))
                add(PlatformDef(Rect(12.4f, RoomBuilders.FLOOR_Y, 3.6f, RoomBuilders.FLOOR_HEIGHT)))
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(6.0f, 5.5f, 3.0f, 0.35f))
            },
            boxes = listOf(
                PushableBoxDef("box_5", "5", Rect(2.4f, 6.82f, 0.78f, 0.78f), value = 5),
            ),
            triggers = listOf(
                TriggerDef("llave", "Llave", Rect(7.05f, 4.6f, 0.9f, 0.9f), TriggerKind.LEVER),
            ),
            valueSlots = listOf(
                ValueSlotDef("scale", "peso", "peso", Rect(4.9f, 7.36f, 1.5f, 0.24f)),
            ),
            bridges = listOf(
                BridgeDef("bridge_final", Rect(9.6f, RoomBuilders.FLOOR_Y, 2.8f, 0.45f), "unlock"),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "unlock"),
        ),
        nodes = listOf(
            CompareNode("peso_ok", "peso", ComparisonOp.GREATER_EQUAL, 5),
            AndNode("unlock", "peso_ok", "llave", label = "&&"),
        ),
        gateDisplays = listOf(
            GateDisplayDef("unlock", "&&", Vec2(11.3f, 3.0f)),
        ),
        compareDisplays = listOf(
            CompareDisplayDef("peso_ok", "peso", ">=", 5, Vec2(5.65f, 2.5f)),
        ),
        wires = listOf(
            WireVisualDef("peso_ok", listOf(Vec2(5.65f, 7.36f), Vec2(5.65f, 3.0f))),
            WireVisualDef("peso_ok", listOf(Vec2(6.95f, 2.5f), Vec2(10.35f, 2.5f))),
            WireVisualDef("llave", listOf(Vec2(7.5f, 5.0f), Vec2(7.5f, 3.3f), Vec2(10.35f, 3.3f))),
            WireVisualDef("unlock", listOf(Vec2(12.25f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
            WireVisualDef("unlock", listOf(Vec2(11.3f, 3.55f), Vec2(11.3f, 7.6f))),
        ),
    )

    /** Sala 15 (final): `(energia > 6) || respaldo` para encender el núcleo de Override Nexus. */
    private fun roomCompoundOr(): LevelDef = LevelDef(
        id = "ala4_or_compound",
        title = "Ala 4 · El Portón Final",
        subtitle = "Reactiva el núcleo con energía > 6 O encendiendo el Respaldo.",
        ruleBadge = "||",
        world = WorldDef(
            spawn = Vec2(0.9f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(6.2f, 5.4f, 3.2f, 0.35f))
            },
            boxes = listOf(
                PushableBoxDef("box_4", "4", Rect(2.2f, 6.82f, 0.78f, 0.78f), value = 4),
                PushableBoxDef("box_8", "8", Rect(3.3f, 6.82f, 0.78f, 0.78f), value = 8),
            ),
            triggers = listOf(
                TriggerDef("respaldo", "R", Rect(7.35f, 4.5f, 0.9f, 0.9f), TriggerKind.LEVER),
            ),
            valueSlots = listOf(
                ValueSlotDef("scale", "E", "energia", Rect(5.1f, 7.36f, 1.5f, 0.24f)),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "heart"),
        ),
        nodes = listOf(
            CompareNode("energia_ok", "energia", ComparisonOp.GREATER_THAN, 6),
            OrNode("heart", "energia_ok", "respaldo", label = "||"),
        ),
        gateDisplays = listOf(
            GateDisplayDef("heart", "||", Vec2(11.3f, 3.0f)),
        ),
        compareDisplays = listOf(
            CompareDisplayDef("energia_ok", "energia", ">", 6, Vec2(5.85f, 2.5f)),
        ),
        wires = listOf(
            WireVisualDef("energia_ok", listOf(Vec2(5.85f, 7.36f), Vec2(5.85f, 3.0f))),
            WireVisualDef("energia_ok", listOf(Vec2(7.15f, 2.5f), Vec2(10.35f, 2.5f))),
            WireVisualDef("respaldo", listOf(Vec2(7.8f, 4.9f), Vec2(7.8f, 3.3f), Vec2(10.35f, 3.3f))),
            WireVisualDef("heart", listOf(Vec2(12.25f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )
}
