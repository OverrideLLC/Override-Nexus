package org.override.nexus.games.logic.model

/**
 * Operadores relacionales soportados para comparar el valor entero de una variable
 * contra un umbral fijo. El resultado siempre es una señal booleana (Sí / No).
 */
enum class ComparisonOp(val symbol: String) {
    /** Verdadero si ambos valores son exactamente iguales (`==`). */
    EQUAL("=="),

    /** Verdadero si ambos valores son distintos (`!=`). */
    NOT_EQUAL("!="),

    /** Verdadero si el valor izquierdo es estrictamente menor (`<`). */
    LESS_THAN("<"),

    /** Verdadero si el valor izquierdo es estrictamente mayor (`>`). */
    GREATER_THAN(">"),

    /** Verdadero si el valor izquierdo es menor o igual (`<=`). */
    LESS_EQUAL("<="),

    /** Verdadero si el valor izquierdo es mayor o igual (`>=`). */
    GREATER_EQUAL(">="),
}
