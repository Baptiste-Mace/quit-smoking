package com.baptistemace.quitsmoking.domain

import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_DAY
import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_HOUR
import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_MINUTE
import org.junit.Assert.assertEquals
import org.junit.Test

class QuitCalculatorTest {
    private val quit = 1_700_000_000_000L
    private val profile = Profile(
        cigarettesPerDay = 20,
        packPrice = 12.0,
        cigarettesPerPack = 20,
        quitEpochMillis = quit,
        pet = PetType.CAT,
        petName = "Minou",
    )

    @Test
    fun `after ten days all values scale with cigarettes avoided`() {
        val s = QuitCalculator.stats(profile, quit + 10 * MILLIS_PER_DAY)
        assertEquals(200.0, s.cigarettesAvoided, 1e-9)
        assertEquals(120.0, s.moneySaved, 1e-9)
        assertEquals(4000.0, s.lifeGainedMinutes, 1e-9)
        assertEquals(2800.0, s.co2Grams, 1e-9)
        assertEquals(740.0, s.waterLiters, 1e-9)
    }

    @Test
    fun `cigarettes avoided are prorated within a day`() {
        val s = QuitCalculator.stats(profile, quit + 12 * MILLIS_PER_HOUR)
        assertEquals(10.0, s.cigarettesAvoided, 1e-9)
        assertEquals(6.0, s.moneySaved, 1e-9)
    }

    @Test
    fun `quit date in the future yields zero`() {
        val s = QuitCalculator.stats(profile, quit - MILLIS_PER_DAY)
        assertEquals(0L, s.elapsedMillis)
        assertEquals(0.0, s.cigarettesAvoided, 0.0)
        assertEquals(0.0, s.moneySaved, 0.0)
    }

    @Test
    fun `zero cigarettes per pack does not divide by zero`() {
        val s = QuitCalculator.stats(profile.copy(cigarettesPerPack = 0), quit + MILLIS_PER_DAY)
        assertEquals(0.0, s.moneySaved, 0.0)
    }

    @Test
    fun `duration parts split elapsed time`() {
        val millis = 3 * MILLIS_PER_DAY + 4 * MILLIS_PER_HOUR + 5 * MILLIS_PER_MINUTE + 6_000
        assertEquals(DurationParts(3, 4, 5, 6), DurationParts.of(millis))
        assertEquals(DurationParts(0, 0, 0, 0), DurationParts.of(-1))
    }

    @Test
    fun `life gained formatting`() {
        assertEquals("12 min", Formatters.lifeGained(12.0))
        assertEquals("2 h 5 min", Formatters.lifeGained(125.0))
        assertEquals("1 j 2 h", Formatters.lifeGained(26 * 60.0))
    }
}
