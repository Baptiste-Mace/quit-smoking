package com.baptistemace.quitsmoking.ui.pets

import androidx.annotation.DrawableRes
import com.baptistemace.quitsmoking.R
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetType

/**
 * Illustrations des animaux, une par stade (15).
 *
 * Images `pet_<animal>_01.webp` … `pet_<animal>_15.webp` (512×512, fond transparent)
 * dans `res/drawable-nodpi/`. Chaque animal doit avoir ses 15 images, et ses noms de
 * stades dans `PetStageNames`.
 */
object PetImages {
    private val BY_PET: Map<PetType, List<Int>> = mapOf(
        PetType.CAT to listOf(
            R.drawable.pet_cat_01, R.drawable.pet_cat_02, R.drawable.pet_cat_03,
            R.drawable.pet_cat_04, R.drawable.pet_cat_05, R.drawable.pet_cat_06,
            R.drawable.pet_cat_07, R.drawable.pet_cat_08, R.drawable.pet_cat_09,
            R.drawable.pet_cat_10, R.drawable.pet_cat_11, R.drawable.pet_cat_12,
            R.drawable.pet_cat_13, R.drawable.pet_cat_14, R.drawable.pet_cat_15,
        ),
        PetType.FISH to listOf(
            R.drawable.pet_fish_01, R.drawable.pet_fish_02, R.drawable.pet_fish_03,
            R.drawable.pet_fish_04, R.drawable.pet_fish_05, R.drawable.pet_fish_06,
            R.drawable.pet_fish_07, R.drawable.pet_fish_08, R.drawable.pet_fish_09,
            R.drawable.pet_fish_10, R.drawable.pet_fish_11, R.drawable.pet_fish_12,
            R.drawable.pet_fish_13, R.drawable.pet_fish_14, R.drawable.pet_fish_15,
        ),
        PetType.DOG to listOf(
            R.drawable.pet_dog_01, R.drawable.pet_dog_02, R.drawable.pet_dog_03,
            R.drawable.pet_dog_04, R.drawable.pet_dog_05, R.drawable.pet_dog_06,
            R.drawable.pet_dog_07, R.drawable.pet_dog_08, R.drawable.pet_dog_09,
            R.drawable.pet_dog_10, R.drawable.pet_dog_11, R.drawable.pet_dog_12,
            R.drawable.pet_dog_13, R.drawable.pet_dog_14, R.drawable.pet_dog_15,
        ),
        PetType.PANDA to listOf(
            R.drawable.pet_panda_01, R.drawable.pet_panda_02, R.drawable.pet_panda_03,
            R.drawable.pet_panda_04, R.drawable.pet_panda_05, R.drawable.pet_panda_06,
            R.drawable.pet_panda_07, R.drawable.pet_panda_08, R.drawable.pet_panda_09,
            R.drawable.pet_panda_10, R.drawable.pet_panda_11, R.drawable.pet_panda_12,
            R.drawable.pet_panda_13, R.drawable.pet_panda_14, R.drawable.pet_panda_15,
        ),
        PetType.NEWT to listOf(
            R.drawable.pet_newt_01, R.drawable.pet_newt_02, R.drawable.pet_newt_03,
            R.drawable.pet_newt_04, R.drawable.pet_newt_05, R.drawable.pet_newt_06,
            R.drawable.pet_newt_07, R.drawable.pet_newt_08, R.drawable.pet_newt_09,
            R.drawable.pet_newt_10, R.drawable.pet_newt_11, R.drawable.pet_newt_12,
            R.drawable.pet_newt_13, R.drawable.pet_newt_14, R.drawable.pet_newt_15,
        ),
        PetType.HEN to listOf(
            R.drawable.pet_hen_01, R.drawable.pet_hen_02, R.drawable.pet_hen_03,
            R.drawable.pet_hen_04, R.drawable.pet_hen_05, R.drawable.pet_hen_06,
            R.drawable.pet_hen_07, R.drawable.pet_hen_08, R.drawable.pet_hen_09,
            R.drawable.pet_hen_10, R.drawable.pet_hen_11, R.drawable.pet_hen_12,
            R.drawable.pet_hen_13, R.drawable.pet_hen_14, R.drawable.pet_hen_15,
        ),
    )

    init {
        require(BY_PET.keys == PetType.entries.toSet())
        BY_PET.values.forEach { require(it.size == PetStage.COUNT) }
    }

    @DrawableRes
    fun of(pet: PetType, stage: PetStage): Int = BY_PET.getValue(pet)[stage.ordinal]
}
