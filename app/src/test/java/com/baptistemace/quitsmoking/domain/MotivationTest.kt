package com.baptistemace.quitsmoking.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MotivationTest {

    @Test
    fun neverRepeatsWithinLastTenOverManyLaunches() {
        val random = Random(42)
        var recent = emptyList<Int>()
        val shown = mutableListOf<Int>()
        repeat(1_000) {
            val picked = MotivationPicker.pick(60, recent, random)
            assertFalse("$picked shown again too soon", picked in shown.takeLast(10))
            shown += picked
            recent = MotivationPicker.remember(recent, picked)
        }
        assertEquals(60, shown.toSet().size)
    }

    @Test
    fun shortListStillReturnsAPhrase() {
        assertEquals(1, MotivationPicker.pick(2, listOf(0), Random(1)))
        assertEquals(0, MotivationPicker.pick(1, listOf(0), Random(1)))
    }

    @Test
    fun ignoresOutOfRangeIndicesAfterListShrinks() {
        val recent = listOf(50, 51, 0, 1)
        repeat(50) {
            val picked = MotivationPicker.pick(3, recent, Random(it))
            assertEquals(2, picked)
        }
    }

    @Test
    fun rememberKeepsLastTenWithoutDuplicates() {
        var recent = emptyList<Int>()
        (0 until 15).forEach { recent = MotivationPicker.remember(recent, it) }
        assertEquals((5 until 15).toList(), recent)
        recent = MotivationPicker.remember(recent, 7)
        assertEquals(10, recent.size)
        assertEquals(7, recent.last())
        assertEquals(1, recent.count { it == 7 })
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val recent = listOf(3, 14, 15)
        assertEquals(recent, MotivationPicker.decode(MotivationPicker.encode(recent)))
        assertTrue(MotivationPicker.decode(null).isEmpty())
        assertEquals(listOf(1, 2), MotivationPicker.decode("1,x,2"))
    }

    @Test
    fun emphasisMarksStarredWordsBold() {
        val segments = Emphasis.parse("Tu n'abandonnes *rien*. Tu te libères.")
        assertEquals(
            listOf(
                Emphasis.Segment("Tu n'abandonnes ", false),
                Emphasis.Segment("rien", true),
                Emphasis.Segment(". Tu te libères.", false),
            ),
            segments,
        )
    }
}
