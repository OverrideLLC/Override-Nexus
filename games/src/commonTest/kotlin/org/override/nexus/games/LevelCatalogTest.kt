package org.override.nexus.games

import org.override.nexus.games.domain.asEvaluator
import org.override.nexus.games.engine.simulation.PlatformerSimulation
import org.override.nexus.games.levels.LevelCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LevelCatalogTest {
    @Test
    fun catalogContainsAllFifteenConceptRoomsWithUniqueIds() {
        val rooms = LevelCatalog.all
        assertEquals(15, rooms.size, "Expected 15 rooms across the 4 wings")
        assertEquals(rooms.size, rooms.map { it.id }.toSet().size, "Room IDs must be unique")
    }

    @Test
    fun everyRoomHasValidDoorSignalAndInstantiatesCleanly() {
        for (room in LevelCatalog.all) {
            val validIds = buildSet {
                room.world.triggers.forEach { add(it.id) }
                room.nodes.forEach { add(it.id) }
            }
            assertTrue(
                room.world.door.signalId in validIds,
                "Room ${room.id} references unknown door signalId=${room.world.door.signalId}",
            )
            for (wire in room.wires) {
                assertTrue(
                    wire.sourceId in validIds,
                    "Room ${room.id} has wire referencing unknown sourceId=${wire.sourceId}",
                )
            }
            val sim = PlatformerSimulation(
                world = room.world,
                signalEvaluator = room.createSignalGraph().asEvaluator(room.initialVars),
            )
            assertTrue(sim.player.x >= 0f && sim.player.x <= room.world.worldWidth)
        }
    }
}
