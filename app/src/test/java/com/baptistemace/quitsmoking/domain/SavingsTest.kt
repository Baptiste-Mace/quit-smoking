package com.baptistemace.quitsmoking.domain

import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_DAY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavingsTest {
    private val profile = Profile(20, 10.0, 20, 0L, PetType.CAT, "Mochi") // 10 € par jour

    @Test
    fun milestonesAreTheSixPaliers() {
        assertEquals(listOf(100, 500, 1_000, 5_000, 10_000, 50_000), Savings.milestones.map { it.amount })
    }

    @Test
    fun progressBetweenPaliers() {
        val start = Savings.progress(50.0)
        assertEquals(0, start.reachedCount)
        assertEquals(100, start.next?.amount)
        assertEquals(0.5f, start.progress, 1e-4f)

        val mid = Savings.progress(1_218.53)
        assertEquals(3, mid.reachedCount)
        assertEquals(5_000, mid.next?.amount)
        assertEquals(3_781.47, mid.remaining, 1e-6)
        assertEquals(218.53f / 4_000f, mid.progress, 1e-4f)

        assertEquals(1, Savings.reachedCount(100.0))
    }

    @Test
    fun allPaliersReached() {
        val done = Savings.progress(60_000.0)
        assertEquals(6, done.reachedCount)
        assertNull(done.next)
        assertEquals(1f, done.progress, 0f)
    }

    @Test
    fun reachedDateFromDailySavings() {
        assertEquals(10.0, Savings.perDay(profile), 1e-9)
        assertEquals(50 * MILLIS_PER_DAY, Savings.reachedAtMillis(profile, Savings.milestones[1]))
        assertNull(Savings.reachedAtMillis(profile.copy(packPrice = 0.0), Savings.milestones[0]))
    }
}
