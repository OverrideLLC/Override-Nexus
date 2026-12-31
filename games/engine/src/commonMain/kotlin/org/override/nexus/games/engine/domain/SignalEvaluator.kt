package org.override.nexus.games.engine.domain

/**
 * Puerto (Inversión de Dependencias) que desacopla el motor físico `:games:engine`
 * de cualquier sistema de reglas o grafo lógico concreto (como `:games:logic`).
 */
interface SignalEvaluator {
    /**
     * Evalúa el estado de todas las señales a partir de las entradas externas activas.
     *
     * @param externalInputs Mapa `triggerId -> active`.
     * @return Mapa completo con el estado resultante de entradas y salidas lógicas.
     */
    fun evaluate(externalInputs: Map<String, Boolean>): Map<String, Boolean>

    /** Reinicia cualquier estado interno (por ejemplo, memorias `LATCH` o variables). */
    fun reset() {}
}
