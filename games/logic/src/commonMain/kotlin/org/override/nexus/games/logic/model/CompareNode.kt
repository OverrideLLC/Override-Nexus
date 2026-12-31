package org.override.nexus.games.logic.model

/**
 * Nodo comparador relacional: evalúa la variable entera [leftVar] contra [rightValue]
 * aplicando [op] para emitir una señal booleana.
 */
data class CompareNode(
    override val id: String,
    val leftVar: String,
    val op: ComparisonOp,
    val rightValue: Int,
    override val label: String = op.symbol,
) : SignalNode {
    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean {
        val left = vars[leftVar] ?: return false
        return when (op) {
            ComparisonOp.EQUAL -> left == rightValue
            ComparisonOp.NOT_EQUAL -> left != rightValue
            ComparisonOp.LESS_THAN -> left < rightValue
            ComparisonOp.GREATER_THAN -> left > rightValue
            ComparisonOp.LESS_EQUAL -> left <= rightValue
            ComparisonOp.GREATER_EQUAL -> left >= rightValue
        }
    }
}
