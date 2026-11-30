package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.baptistemace.quitsmoking.domain.PetGrowth
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetStageNames
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.pets.PetIllustration
import com.baptistemace.quitsmoking.ui.theme.Nature

private const val GRID_COLUMNS = 5

@Composable
fun PetScreen(profile: Profile, now: Long) {
    val elapsed = (now - profile.quitEpochMillis).coerceAtLeast(0L)
    val growth = PetGrowth.progress(elapsed)
    var openedStage by rememberSaveable { mutableStateOf<PetStage?>(null) }
    openedStage?.let { StageGallery(profile, growth.stage, it) { openedStage = null } }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenTitle(
            profile.petName,
            "${profile.pet.label} · ${PetStageNames.of(profile.pet, growth.stage)} · " +
                "stade ${growth.stage.number}/${PetStage.COUNT}",
        )
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SectionCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    PetAvatar(profile.pet, growth.stage, 220.dp)
                    StageProgressBar(growth, profile.pet, Modifier.padding(top = 16.dp))
                }
            }
            Text(
                "Évolution",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 8.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PetStage.entries.chunked(GRID_COLUMNS).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { stage ->
                            StageCell(profile, stage, growth.stage, Modifier.weight(1f)) { openedStage = stage }
                        }
                    }
                }
            }
            Text(
                "${profile.petName} grandit avec toi : chaque stade se débloque en restant sans tabac, " +
                    "de 24 h jusqu'à 15 ans. Touche un stade gagné pour le revoir en grand.",
                style = MaterialTheme.typography.bodySmall,
                color = Nature.TextMuted,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Composable
private fun StageCell(
    profile: Profile,
    stage: PetStage,
    current: PetStage,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val isCurrent = stage == current
    val locked = stage.ordinal > current.ordinal
    Column(
        modifier
            .clip(shape)
            .background(Color.White)
            .border(if (isCurrent) 2.dp else 0.dp, if (isCurrent) Nature.Green else Color.Transparent, shape)
            .clickable(enabled = !locked, onClickLabel = "Voir le stade", onClick = onOpen)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PetIllustration(profile.pet, stage, Modifier.fillMaxWidth(), locked = locked)
        Text(
            if (locked) "?" else PetStageNames.of(profile.pet, stage),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (isCurrent) Nature.Green else Nature.TextMuted,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            stage.timeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = Nature.TextMuted,
        )
    }
}
