package org.override.nexus.games.logic.graph

import org.override.nexus.games.logic.model.LatchNode
import org.override.nexus.games.logic.model.SignalNode

/**
 * Motor lógico en Kotlin puro (sin dependencias de UI ni física).
 *
 * Mantiene un mapa de variables enteras (operación de asignación `=`) y evalúa
 * una lista ordenada de [SignalNode] a partir de entradas externas (palancas, placas, etc.).
 *
 * @property nodes Nodos ordenados topológicamente (cada nodo solo debe depender de entradas
 * externas o nodos declarados antes que él).
 */
class SignalGraph(
    val nodes: List<SignalNode>,
    initialVars: Map<String, Int> = emptyMap(),
) {
    /** Estado actual de las variables numéricas del nivel. */
    val variables: MutableMap<String, Int> = initialVars.toMutableMap()

    /** Último resultado calculado para cada id de entrada externa y nodo. */
    val signals: MutableMap<String, Boolean> = mutableMapOf()

    /** Asigna (o sobrescribe) el valor de una variable (`varName = value`). */
    fun assign(varName: String, value: Int) {
        variables[varName] = value
    }

    /** Reinicia variables, señales y cualquier memoria interna ([LatchNode]). */
    fun reset(initialVars: Map<String, Int> = emptyMap()) {
        variables.clear()
        variables.putAll(initialVars)
        signals.clear()
        nodes.forEach { node ->
            if (node is LatchNode) node.reset()
        }
    }

    /**
     * Evalúa el grafo completo usando [externalInputs] como entradas base.
     *
     * @return Mapa actualizado con el estado booleano de entradas y salidas de cada nodo.
     */
    fun evaluate(externalInputs: Map<String, Boolean>): Map<String, Boolean> {
        signals.clear()
        signals.putAll(externalInputs)
        for (node in nodes) {
            signals[node.id] = node.evaluate(signals, variables)
        }
        return signals
    }
}
