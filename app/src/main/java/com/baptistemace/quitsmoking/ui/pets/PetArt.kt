package com.baptistemace.quitsmoking.ui.pets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import com.baptistemace.quitsmoking.domain.PetGrowth
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetType

/**
 * Illustration d'un animal à un stade donné ([PetImages]). [locked] affiche le stade grisé
 * (pas encore atteint). Avec [grow], l'image grandit avec le stade ([PetGrowth.imageScale]),
 * pieds posés en bas du cadre.
 */
@Composable
fun PetIllustration(
    pet: PetType,
    stage: PetStage,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
    grow: Boolean = true,
) {
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.BottomCenter) {
        Image(
            painter = painterResource(PetImages.of(pet, stage)),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(if (grow) PetGrowth.imageScale(stage) else 1f),
            colorFilter = if (locked) LockedFilter else null,
            alpha = if (locked) 0.35f else 1f,
        )
    }
}

private val LockedFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
