package com.baptistemace.quitsmoking.domain

import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_DAY
import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_HOUR
import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_MINUTE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PetGrowthTest {
    @Test
    fun `stage thresholds`() {
        assertEquals(PetStage.BABY, PetGrowth.stageFor(0))
        assertEquals(PetStage.BABY, PetGrowth.stageFor(7 * MILLIS_PER_DAY - 1))
        assertEquals(PetStage.ONE_WEEK, PetGrowth.stageFor(7 * MILLIS_PER_DAY))
        assertEquals(PetStage.ONE_MONTH, PetGrowth.stageFor(30 * MILLIS_PER_DAY))
        assertEquals(PetStage.THREE_MONTHS, PetGrowth.stageFor(90 * MILLIS_PER_DAY))
        assertEquals(PetStage.SIX_MONTHS, PetGrowth.stageFor(180 * MILLIS_PER_DAY))
        assertEquals(PetStage.ONE_YEAR, PetGrowth.stageFor(365 * MILLIS_PER_DAY))
        assertEquals(PetStage.ONE_YEAR, PetGrowth.stageFor(5000 * MILLIS_PER_DAY))
    }

    @Test
    fun `progress towards next stage`() {
        val p = PetGrowth.progress(3 * MILLIS_PER_DAY + 12 * MILLIS_PER_HOUR)
        assertEquals(PetStage.BABY, p.stage)
        assertEquals(PetStage.ONE_WEEK, p.next)
        assertEquals(0.5f, p.progress, 1e-6f)
        assertEquals(3 * MILLIS_PER_DAY + 12 * MILLIS_PER_HOUR, p.remainingMillis)

        val q = PetGrowth.progress(60 * MILLIS_PER_DAY)
        assertEquals(PetStage.ONE_MONTH, q.stage)
        assertEquals(0.5f, q.progress, 1e-6f)
    }

    @Test
    fun `final stage is complete`() {
        val p = PetGrowth.progress(400 * MILLIS_PER_DAY)
        assertEquals(PetStage.ONE_YEAR, p.stage)
        assertNull(p.next)
        assertEquals(1f, p.progress, 0f)
        assertEquals(0L, p.remainingMillis)
    }

    @Test
    fun `negative elapsed time is treated as baby`() {
        val p = PetGrowth.progress(-MILLIS_PER_DAY)
        assertEquals(PetStage.BABY, p.stage)
        assertEquals(0f, p.progress, 0f)
    }

    @Test
    fun `benefits timeline status`() {
        assertEquals(12, Benefits.all.size)
        val statuses = Benefits.statuses(10 * MILLIS_PER_HOUR)
        assertTrue(statuses[0].achieved) // 20 min
        assertTrue(statuses[1].achieved) // 8 h
        assertFalse(statuses[2].achieved) // 24 h
        assertEquals(10f / 24f, statuses[2].progress, 1e-6f)
        assertEquals(2, Benefits.achievedCount(10 * MILLIS_PER_HOUR))
        assertEquals(0, Benefits.achievedCount(19 * MILLIS_PER_MINUTE))
        assertEquals(12, Benefits.achievedCount(15 * 365 * MILLIS_PER_DAY))
    }

    @Test
    fun `pet type falls back to cat for unknown names`() {
        assertEquals(PetType.NEWT, PetType.fromName("NEWT"))
        assertEquals(PetType.CAT, PetType.fromName("DRAGON"))
        assertEquals(PetType.CAT, PetType.fromName(null))
    }
}
