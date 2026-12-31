package org.override.nexus.games.levels

import org.override.nexus.games.domain.LevelDef

/**
 * Catálogo ordenado de las 15 salas de Override Nexus repartidas en 4 alas:
 * - Ala 1: `=` (1 sala)
 * - Ala 2: `WIRE`, `NOT`, `OR`, `AND`, `XOR`, `LATCH` (6 salas)
 * - Ala 3: `==`, `!=`, `<`, `>`, `<=`, `>=` (6 salas)
 * - Ala 4: `&&`, `||` (2 salas)
 */
object LevelCatalog {
    val all: List<LevelDef> = buildList {
        addAll(Ala1Levels.rooms)
        addAll(Ala2Levels.rooms)
        addAll(Ala3Levels.rooms)
        addAll(Ala4Levels.rooms)
    }
}
