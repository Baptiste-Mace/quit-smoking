package com.baptistemace.quitsmoking.ui.pets

import androidx.annotation.DrawableRes
import com.baptistemace.quitsmoking.R

/**
 * Vignettes des bienfaits, dans l'ordre de `Benefits.all`
 * (`benefit_01.webp` … `benefit_12.webp` dans `res/drawable-nodpi/`).
 */
object BenefitImages {
    @DrawableRes
    val all: List<Int> = listOf(
        R.drawable.benefit_01, R.drawable.benefit_02, R.drawable.benefit_03,
        R.drawable.benefit_04, R.drawable.benefit_05, R.drawable.benefit_06,
        R.drawable.benefit_07, R.drawable.benefit_08, R.drawable.benefit_09,
        R.drawable.benefit_10, R.drawable.benefit_11, R.drawable.benefit_12,
    )
}
