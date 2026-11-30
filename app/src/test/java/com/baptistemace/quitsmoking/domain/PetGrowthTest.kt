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
    fun `fifteen stage thresholds`() {
        val expected = listOf(
            0L, 24 * MILLIS_PER_HOUR, 72 * MILLIS_PER_HOUR, 7 * MILLIS_PER_DAY, 14 * MILLIS_PER_DAY,
            30 * MILLIS_PER_DAY, 60 * MILLIS_PER_DAY, 90 * MILLIS_PER_DAY, 180 * MILLIS_PER_DAY,
            270 * MILLIS_PER_DAY, 365 * MILLIS_PER_DAY, 730 * MILLIS_PER_DAY, 1825 * MILLIS_PER_DAY,
            3650 * MILLIS_PER_DAY, 5475 * MILLIS_PER_DAY,
        )
        assertEquals(15, PetStage.COUNT)
        PetStage.entries.forEachIndexed { i, stage ->
            assertEquals(i + 1, stage.number)
            assertEquals(expected[i], stage.thresholdMillis)
            assertEquals(stage, PetGrowth.stageFor(expected[i]))
            if (i > 0) assertEquals(PetStage.entries[i - 1], PetGrowth.stageFor(expected[i] - 1))
        }
        assertEquals(PetStage.S15, PetGrowth.stageFor(20 * 365 * MILLIS_PER_DAY))
    }

    @Test
    fun `progress towards next stage`() {
        val p = PetGrowth.progress(12 * MILLIS_PER_HOUR)
        assertEquals(PetStage.S01, p.stage)
        assertEquals(PetStage.S02, p.next)
        assertEquals(0.5f, p.progress, 1e-6f)
        assertEquals(12 * MILLIS_PER_HOUR, p.remainingMillis)

        val q = PetGrowth.progress(22 * MILLIS_PER_DAY)
        assertEquals(PetStage.S05, q.stage)
        assertEquals(PetStage.S06, q.next)
        assertEquals(0.5f, q.progress, 1e-6f)
        assertEquals(8 * MILLIS_PER_DAY, q.remainingMillis)
    }

    @Test
    fun `final stage is complete`() {
        val p = PetGrowth.progress(16 * 365 * MILLIS_PER_DAY)
        assertEquals(PetStage.S15, p.stage)
        assertNull(p.next)
        assertEquals(1f, p.progress, 0f)
        assertEquals(0L, p.remainingMillis)
    }

    @Test
    fun `image grows from 62 to 100 percent across stages`() {
        assertEquals(0.62f, PetGrowth.imageScale(PetStage.S01), 1e-6f)
        assertEquals(0.81f, PetGrowth.imageScale(PetStage.S08), 1e-6f)
        assertEquals(1f, PetGrowth.imageScale(PetStage.S15), 1e-6f)
        PetStage.entries.zipWithNext().forEach { (a, b) ->
            assertTrue(PetGrowth.imageScale(a) < PetGrowth.imageScale(b))
        }
    }

    @Test
    fun `negative elapsed time is treated as first stage`() {
        val p = PetGrowth.progress(-MILLIS_PER_DAY)
        assertEquals(PetStage.S01, p.stage)
        assertEquals(0f, p.progress, 0f)
    }

    @Test
    fun `each pet has its own 15 stage names`() {
        assertEquals("Enfumé", PetStageNames.of(PetType.CAT, PetStage.S01))
        assertEquals("Oreilles-feuilles", PetStageNames.of(PetType.CAT, PetStage.S06))
        assertEquals("Esprit ailé", PetStageNames.of(PetType.CAT, PetStage.S15))
        assertEquals("Éclaboussure", PetStageNames.of(PetType.FISH, PetStage.S04))
        assertEquals("Cornes d’or", PetStageNames.of(PetType.FISH, PetStage.S11))
        assertEquals("Dragon céleste", PetStageNames.of(PetType.FISH, PetStage.S15))
        assertEquals("Souffle vert", PetStageNames.of(PetType.DOG, PetStage.S09))
        assertEquals("Hurleur", PetStageNames.of(PetType.DOG, PetStage.S14))
        assertEquals("Esprit étoilé", PetStageNames.of(PetType.DOG, PetStage.S15))
        assertEquals("Taches dorées", PetStageNames.of(PetType.NEWT, PetStage.S08))
        assertEquals("Esprit irisé", PetStageNames.of(PetType.NEWT, PetStage.S15))
        assertEquals("Œuf enfumé", PetStageNames.of(PetType.HEN, PetStage.S01))
        assertEquals("Phénix céleste", PetStageNames.of(PetType.HEN, PetStage.S15))
        assertEquals("Kung-fu", PetStageNames.of(PetType.PANDA, PetStage.S09))
        assertEquals("Sage céleste", PetStageNames.of(PetType.PANDA, PetStage.S15))
        PetType.entries.forEach { pet ->
            assertEquals(15, PetStage.entries.map { PetStageNames.of(pet, it) }.distinct().size)
        }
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
