package org.override.nexus.games.domain

import org.override.nexus.games.engine.domain.SignalEvaluator
import org.override.nexus.games.engine.domain.WorldDef
import org.override.nexus.games.engine.math.Vec2
import org.override.nexus.games.logic.graph.SignalGraph
import org.override.nexus.games.logic.model.SignalNode

/** Posición y etiqueta visual de una placa de compuerta lógica en la pared. */
data class GateDisplayDef(
    val nodeId: String,
    val label: String,
    val pos: Vec2,
)

/**
 * Placa visual de comparación en vivo (por ejemplo: `peso >= 5` → `3 >= 5` o `5 >= 5`).
 */
data class CompareDisplayDef(
    val nodeId: String,
    val variableName: String,
    val opSymbol: String,
    val threshold: Int,
    val pos: Vec2,
)

/** Trayectoria poligonal de un canal de luz conectado a la señal [sourceId]. */
data class WireVisualDef(
    val sourceId: String,
    val points: List<Vec2>,
)

/**
 * Definición completa de una sala de Override Nexus.
 * Une la geometría física ([world]), el circuito lógico ([nodes]) y su representación visual.
 */
data class LevelDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val ruleBadge: String,
    val world: WorldDef,
    val nodes: List<SignalNode>,
    val gateDisplays: List<GateDisplayDef>,
    val wires: List<WireVisualDef>,
    val compareDisplays: List<CompareDisplayDef> = emptyList(),
    val initialVars: Map<String, Int> = emptyMap(),
) {
    /** Crea una instancia fresca de [SignalGraph] lista para simular la sala. */
    fun createSignalGraph(): SignalGraph = SignalGraph(nodes, initialVars)
}

/**
 * Adapta un [SignalGraph] (`:games:logic`) al puerto [SignalEvaluator] (`:games:engine`)
 * para mantener ambos módulos desacoplados entre sí.
 */
fun SignalGraph.asEvaluator(initialVars: Map<String, Int> = emptyMap()): SignalEvaluator =
    object : SignalEvaluator {
        override fun evaluate(externalInputs: Map<String, Boolean>): Map<String, Boolean> =
            this@asEvaluator.evaluate(externalInputs)

        override fun evaluate(
            externalInputs: Map<String, Boolean>,
            externalVars: Map<String, Int?>,
        ): Map<String, Boolean> {
            // Sincroniza el estado de cada ranura/báscula con las variables del grafo.
            for ((varName, value) in externalVars) {
                if (value != null) {
                    this@asEvaluator.assign(varName, value)
                } else {
                    this@asEvaluator.variables.remove(varName)
                }
            }
            return this@asEvaluator.evaluate(externalInputs)
        }

        override fun reset() {
            this@asEvaluator.reset(initialVars)
        }
    }
