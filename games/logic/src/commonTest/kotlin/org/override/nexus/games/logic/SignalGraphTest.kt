package org.override.nexus.games.logic

import org.override.nexus.games.logic.graph.SignalGraph
import org.override.nexus.games.logic.model.AndNode
import org.override.nexus.games.logic.model.CompareNode
import org.override.nexus.games.logic.model.ComparisonOp
import org.override.nexus.games.logic.model.LatchNode
import org.override.nexus.games.logic.model.NotNode
import org.override.nexus.games.logic.model.OrNode
import org.override.nexus.games.logic.model.WireNode
import org.override.nexus.games.logic.model.XorNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SignalGraphTest {
    @Test
    fun wireAndNotMirrorAndInvert() {
        val graph = SignalGraph(
            listOf(
                WireNode("w", "in"),
                NotNode("n", "in"),
            )
        )

        val off = graph.evaluate(mapOf("in" to false))
        assertFalse(off["w"] == true)
        assertTrue(off["n"] == true)

        val on = graph.evaluate(mapOf("in" to true))
        assertTrue(on["w"] == true)
        assertFalse(on["n"] == true)
    }

    @Test
    fun orAndXorTruthTables() {
        val graph = SignalGraph(
            listOf(
                OrNode("or", "a", "b"),
                AndNode("and", "a", "b"),
                XorNode("xor", "a", "b"),
            )
        )

        val ff = graph.evaluate(mapOf("a" to false, "b" to false))
        assertEquals(false, ff["or"])
        assertEquals(false, ff["and"])
        assertEquals(false, ff["xor"])

        val tf = graph.evaluate(mapOf("a" to true, "b" to false))
        assertEquals(true, tf["or"])
        assertEquals(false, tf["and"])
        assertEquals(true, tf["xor"])

        val tt = graph.evaluate(mapOf("a" to true, "b" to true))
        assertEquals(true, tt["or"])
        assertEquals(true, tt["and"])
        assertEquals(false, tt["xor"])
    }

    @Test
    fun latchRemembersStateAfterRelease() {
        val graph = SignalGraph(listOf(LatchNode("latch", setId = "s", resetId = "r")))

        assertEquals(false, graph.evaluate(mapOf("s" to false, "r" to false))["latch"])
        assertEquals(true, graph.evaluate(mapOf("s" to true, "r" to false))["latch"])
        assertEquals(true, graph.evaluate(mapOf("s" to false, "r" to false))["latch"])
        assertEquals(false, graph.evaluate(mapOf("s" to false, "r" to true))["latch"])
        assertEquals(false, graph.evaluate(mapOf("s" to false, "r" to false))["latch"])
    }

    @Test
    fun assignAndCompareSupportCompoundLogic() {
        val graph = SignalGraph(
            nodes = listOf(
                CompareNode("enoughCoins", "coins", ComparisonOp.GREATER_EQUAL, 5),
                CompareNode("diffKey", "key", ComparisonOp.NOT_EQUAL, 0),
                AndNode("unlock", "enoughCoins", "diffKey"),
            ),
            initialVars = mapOf("coins" to 2, "key" to 1),
        )

        assertEquals(false, graph.evaluate(emptyMap())["unlock"])

        graph.assign("coins", 5)
        assertEquals(true, graph.evaluate(emptyMap())["enoughCoins"])
        assertEquals(true, graph.evaluate(emptyMap())["unlock"])

        graph.assign("key", 0)
        assertEquals(false, graph.evaluate(emptyMap())["unlock"])
    }
}
