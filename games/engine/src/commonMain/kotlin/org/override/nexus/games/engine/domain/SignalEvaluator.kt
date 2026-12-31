package org.override.nexus.games.engine.domain

/**
 * Puerto (Inversión de Dependencias) que desacopla el motor físico `:games:engine`
 * de cualquier sistema de reglas o grafo lógico concreto (como `:games:logic`).
 */
interface SignalEvaluator {
    /**
     * Evalúa el estado de todas las señales a partir de las entradas booleanas activas.
     *
     * @param externalInputs Mapa `triggerId -> active`.
     * @return Mapa completo con el estado resultante de entradas y salidas lógicas.
     */
    fun evaluate(externalInputs: Map<String, Boolean>): Map<String, Boolean>

    /**
     * Variante extendida que además recibe variables enteras leídas de ranuras o básculas
     * (`variableName -> value?`). Por defecto delega en [evaluate] para mantener compatibilidad.
     */
    fun evaluate(
        externalInputs: Map<String, Boolean>,
        externalVars: Map<String, Int?>,
    ): Map<String, Boolean> = evaluate(externalInputs)

    /** Reinicia cualquier estado interno (por ejemplo, memorias `LATCH` o variables). */
    fun reset() {}
}
