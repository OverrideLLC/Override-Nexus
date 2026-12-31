package org.override.nexus.games.levels

import org.override.nexus.games.domain.CompareDisplayDef
import org.override.nexus.games.domain.LevelDef
import org.override.nexus.games.domain.WireVisualDef
import org.override.nexus.games.engine.domain.DoorDef
import org.override.nexus.games.engine.domain.PushableBoxDef
import org.override.nexus.games.engine.domain.ValueSlotDef
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.math.Rect
import org.override.nexus.games.engine.math.Vec2
import org.override.nexus.games.logic.model.CompareNode
import org.override.nexus.games.logic.model.ComparisonOp

/**
 * Ala 1 · El Almacén: introduce el concepto de asignación de variables (`=`).
 */
object Ala1Levels {
    val rooms: List<LevelDef> = listOf(
        roomAssign(),
    )

    /**
     * Sala 1: muestra cómo una ranura con etiqueta (`valor`) guarda el número de la caja
     * que se coloca encima y reemplaza al valor anterior (`2` -> `5`).
     */
    private fun roomAssign(): LevelDef = LevelDef(
        id = "ala1_assign",
        title = "Ala 1 · La Caja con Etiqueta",
        subtitle = "Primero guarda el 2 y luego reemplázalo por el 5 en la ranura valor.",
        ruleBadge = "=",
        world = WorldDef(
            spawn = Vec2(1.0f, 6.2f),
            platforms = buildList {
                add(RoomBuilders.fullFloor())
                addAll(RoomBuilders.standardSideWalls())
                add(RoomBuilders.oneWayPlatform(2.2f, 5.5f, 2.8f, 0.35f))
            },
            boxes = listOf(
                PushableBoxDef("box_2", "2", Rect(3.2f, 6.82f, 0.78f, 0.78f), value = 2),
                PushableBoxDef("box_5", "5", Rect(2.7f, 4.72f, 0.78f, 0.78f), value = 5),
            ),
            triggers = emptyList(),
            valueSlots = listOf(
                ValueSlotDef("slot_valor", "valor", "valor", Rect(7.2f, 7.36f, 1.5f, 0.24f)),
            ),
            door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "ok"),
        ),
        nodes = listOf(CompareNode("ok", "valor", ComparisonOp.EQUAL, 5)),
        gateDisplays = emptyList(),
        compareDisplays = listOf(
            CompareDisplayDef("ok", "valor", "==", 5, Vec2(10.8f, 3.0f)),
        ),
        wires = listOf(
            WireVisualDef("ok", listOf(Vec2(7.95f, 7.36f), Vec2(7.95f, 3.0f), Vec2(9.5f, 3.0f))),
            WireVisualDef("ok", listOf(Vec2(12.1f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
        ),
    )
}
