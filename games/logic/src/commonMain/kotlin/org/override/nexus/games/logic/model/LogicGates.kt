package org.override.nexus.games.logic.model

/**
 * Compuerta identidad / cable (`WIRE`).
 * Reproducirá exactamente el estado de [inputId].
 */
data class WireNode(
    override val id: String,
    val inputId: String,
    override val label: String = "WIRE",
) : SignalNode {
    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean =
        signals[inputId] == true
}

/**
 * Compuerta inversora (`NOT`).
 * Entrega `true` únicamente cuando [inputId] está apagado (`false` o ausente).
 */
data class NotNode(
    override val id: String,
    val inputId: String,
    override val label: String = "NOT",
) : SignalNode {
    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean =
        signals[inputId] != true
}

/**
 * Compuerta disyunción inclusiva (`OR`).
 * Se enciende si al menos una de las dos entradas ([inputA] o [inputB]) está activa.
 */
data class OrNode(
    override val id: String,
    val inputA: String,
    val inputB: String,
    override val label: String = "OR",
) : SignalNode {
    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean =
        (signals[inputA] == true) || (signals[inputB] == true)
}

/**
 * Compuerta conjunción (`AND`).
 * Se enciende únicamente cuando ambas entradas ([inputA] y [inputB]) están activas a la vez.
 */
data class AndNode(
    override val id: String,
    val inputA: String,
    val inputB: String,
    override val label: String = "AND",
) : SignalNode {
    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean =
        (signals[inputA] == true) && (signals[inputB] == true)
}

/**
 * Compuerta disyunción exclusiva (`XOR`).
 * Se enciende cuando exactamente una entrada está activa y la otra está apagada.
 */
data class XorNode(
    override val id: String,
    val inputA: String,
    val inputB: String,
    override val label: String = "XOR",
) : SignalNode {
    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean =
        (signals[inputA] == true) xor (signals[inputB] == true)
}
