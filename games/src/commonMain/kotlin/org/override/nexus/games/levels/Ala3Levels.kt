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
 * Ala 3 · El Salón de las Balanzas: operadores de comparación que convierten
 * números en señales de Sí / No (`==`, `!=`, `<`, `>`, `<=`, `>=`).
 */
object Ala3Levels {
    val rooms: List<LevelDef> = listOf(
        roomEqual(),
        roomNotEqual(),
        roomLessThan(),
        roomGreaterThan(),
        roomLessEqual(),
        roomGreaterEqual(),
    )

    private fun roomEqual(): LevelDef = scaleRoom(
        id = "ala3_eq",
        title = "Ala 3 · El Espejo Gemelo",
        subtitle = "La puerta solo abre si el peso es exactamente igual a 4.",
        ruleBadge = "==",
        op = ComparisonOp.EQUAL,
        threshold = 4,
        boxFloorValue = 2,
        boxShelfValue = 4,
        placeFirstBoxOnScale = false,
    )

    private fun roomNotEqual(): LevelDef = scaleRoom(
        id = "ala3_neq",
        title = "Ala 3 · La Cerradura Distinta",
        subtitle = "Quita la caja 4 y pon otra que sea diferente de 4.",
        ruleBadge = "!=",
        op = ComparisonOp.NOT_EQUAL,
        threshold = 4,
        boxFloorValue = 4,
        boxShelfValue = 7,
        placeFirstBoxOnScale = true,
    )

    private fun roomLessThan(): LevelDef = scaleRoom(
        id = "ala3_lt",
        title = "Ala 3 · El Puente Ligero",
        subtitle = "Solo pasa un peso estrictamente menor que 5.",
        ruleBadge = "<",
        op = ComparisonOp.LESS_THAN,
        threshold = 5,
        boxFloorValue = 5,
        boxShelfValue = 3,
        placeFirstBoxOnScale = false,
    )

    private fun roomGreaterThan(): LevelDef = scaleRoom(
        id = "ala3_gt",
        title = "Ala 3 · La Placa Pesada",
        subtitle = "Necesitas un peso estrictamente mayor que 5. ¡5 no alcanza!",
        ruleBadge = ">",
        op = ComparisonOp.GREATER_THAN,
        threshold = 5,
        boxFloorValue = 5,
        boxShelfValue = 8,
        placeFirstBoxOnScale = false,
    )

    private fun roomLessEqual(): LevelDef = scaleRoom(
        id = "ala3_lte",
        title = "Ala 3 · El Límite Exacto",
        subtitle = "Con <= el empate también vale: 5 sí pasa.",
        ruleBadge = "<=",
        op = ComparisonOp.LESS_EQUAL,
        threshold = 5,
        boxFloorValue = 7,
        boxShelfValue = 5,
        placeFirstBoxOnScale = false,
    )

    private fun roomGreaterEqual(): LevelDef = scaleRoom(
        id = "ala3_gte",
        title = "Ala 3 · La Báscula del Empate",
        subtitle = "Empuja una caja sobre la báscula: si peso >= 5, la puerta se abre.",
        ruleBadge = ">=",
        op = ComparisonOp.GREATER_EQUAL,
        threshold = 5,
        boxFloorValue = 3,
        boxShelfValue = 5,
        placeFirstBoxOnScale = false,
    )

    /**
     * Plantilla compartida para salas de comparación en báscula.
     * Mantiene consistencia visual para que el niño se concentre solo en la regla nueva.
     */
    private fun scaleRoom(
        id: String,
        title: String,
        subtitle: String,
        ruleBadge: String,
        op: ComparisonOp,
        threshold: Int,
        boxFloorValue: Int,
        boxShelfValue: Int,
        placeFirstBoxOnScale: Boolean,
    ): LevelDef {
        val firstBoxX = if (placeFirstBoxOnScale) 7.55f else 3.6f
        return LevelDef(
            id = id,
            title = title,
            subtitle = subtitle,
            ruleBadge = ruleBadge,
            world = WorldDef(
                spawn = Vec2(1.0f, 6.2f),
                platforms = buildList {
                    add(RoomBuilders.fullFloor())
                    addAll(RoomBuilders.standardSideWalls())
                    add(RoomBuilders.oneWayPlatform(2.2f, 5.5f, 2.8f, 0.35f))
                },
                boxes = listOf(
                    PushableBoxDef("box_a", "$boxFloorValue", Rect(firstBoxX, 6.82f, 0.78f, 0.78f), value = boxFloorValue),
                    PushableBoxDef("box_b", "$boxShelfValue", Rect(2.7f, 4.72f, 0.78f, 0.78f), value = boxShelfValue),
                ),
                triggers = emptyList(),
                valueSlots = listOf(
                    ValueSlotDef("scale", "peso", "peso", Rect(7.2f, 7.36f, 1.5f, 0.24f)),
                ),
                door = DoorDef("exit", Rect(13.8f, 5.4f, 1.0f, 2.2f), "peso_ok"),
            ),
            nodes = listOf(CompareNode("peso_ok", "peso", op, threshold)),
            gateDisplays = emptyList(),
            compareDisplays = listOf(
                CompareDisplayDef("peso_ok", "peso", op.symbol, threshold, Vec2(10.8f, 3.0f)),
            ),
            wires = listOf(
                WireVisualDef("peso_ok", listOf(Vec2(7.95f, 7.36f), Vec2(7.95f, 3.0f), Vec2(9.5f, 3.0f))),
                WireVisualDef("peso_ok", listOf(Vec2(12.1f, 3.0f), Vec2(14.3f, 3.0f), Vec2(14.3f, 5.4f))),
            ),
        )
    }
}
