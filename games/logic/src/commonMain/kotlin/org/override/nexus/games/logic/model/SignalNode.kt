package org.override.nexus.games.logic.model

/**
 * Contrato común para cualquier nodo evaluable dentro de un grafo de señales.
 *
 * Cada nodo lee señales previas ([signals]) y variables enteras ([vars]) para
 * producir un único resultado booleano (encendido/apagado).
 */
sealed interface SignalNode {
    /** Identificador único del nodo dentro del grafo (también actúa como id de señal de salida). */
    val id: String

    /** Etiqueta corta que se muestra en pantalla (por ejemplo: `"OR"`, `"XOR"`, `">="`). */
    val label: String

    /** Calcula el estado actual de la salida del nodo a partir de las entradas disponibles. */
    fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean
}
