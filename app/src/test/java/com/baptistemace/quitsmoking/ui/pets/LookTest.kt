package com.baptistemace.quitsmoking.ui.pets

import com.baptistemace.quitsmoking.domain.PetStage
import org.junit.Assert.assertEquals
import org.junit.Test

class LookTest {
    @Test
    fun `fifteen stages map onto the six vector looks`() {
        val looks = PetStage.entries.map { Look.of(it) }
        assertEquals(
            listOf(
                Look.BABY, Look.BABY, Look.BABY,
                Look.ONE_WEEK, Look.ONE_WEEK,
                Look.ONE_MONTH, Look.ONE_MONTH,
                Look.THREE_MONTHS,
                Look.SIX_MONTHS, Look.SIX_MONTHS,
                Look.ONE_YEAR, Look.ONE_YEAR, Look.ONE_YEAR, Look.ONE_YEAR, Look.ONE_YEAR,
            ),
            looks,
        )
    }
}
