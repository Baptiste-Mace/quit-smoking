package com.baptistemace.quitsmoking.ui.pets

import com.baptistemace.quitsmoking.domain.Benefits
import org.junit.Assert.assertEquals
import org.junit.Test

class BenefitImagesTest {
    @Test
    fun oneDistinctImagePerBenefit() {
        assertEquals(12, BenefitImages.all.size)
        assertEquals(Benefits.all.size, BenefitImages.all.size)
        assertEquals(BenefitImages.all.size, BenefitImages.all.toSet().size)
    }
}
