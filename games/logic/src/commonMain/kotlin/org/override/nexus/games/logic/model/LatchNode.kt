package org.override.nexus.games.logic.model

/**
 * Cerrojo SR básico (`LATCH`): representa memoria binaria de 1 bit.
 *
 * A diferencia de las compuertas combinacionales, conserva su estado ([stored])
 * después de soltar el botón [setId]. Solo vuelve a `false` cuando se activa [resetId].
 */
data class LatchNode(
    override val id: String,
    val setId: String,
    val resetId: String,
    val initialState: Boolean = false,
    override val label: String = "LATCH",
) : SignalNode {
    /** Último estado memorizado por el cerrojo. */
    var stored: Boolean = initialState
        private set

    /** Restaura el cerrojo a su estado inicial (por ejemplo, al reiniciar la sala). */
    fun reset() {
        stored = initialState
    }

    override fun evaluate(signals: Map<String, Boolean>, vars: Map<String, Int>): Boolean {
        val setActive = signals[setId] == true
        val resetActive = signals[resetId] == true

        // Si ambos se activan a la vez, se conserva el último estado válido para evitar ambigüedad.
        if (setActive && !resetActive) {
            stored = true
        } else if (resetActive && !setActive) {
            stored = false
        }
        return stored
    }
}
