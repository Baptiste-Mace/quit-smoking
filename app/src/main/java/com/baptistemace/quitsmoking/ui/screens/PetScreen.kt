package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.baptistemace.quitsmoking.domain.PetGrowth
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.theme.Nature

@Composable
fun PetScreen(profile: Profile, now: Long) {
    val elapsed = (now - profile.quitEpochMillis).coerceAtLeast(0L)
    val growth = PetGrowth.progress(elapsed)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenTitle(profile.petName, "${profile.pet.label} · stade ${growth.stage.label}")
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SectionCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    PetAvatar(profile.pet, growth.stage, 220.dp)
                    StageProgressBar(growth, Modifier.padding(top = 16.dp))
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
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PetStage.entries.forEach { stage ->
                    val unlocked = stage.ordinal <= growth.stage.ordinal
                    Column(
                        Modifier
                            .width(84.dp)
                            .alpha(if (unlocked) 1f else 0.35f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PetAvatar(profile.pet, stage, 76.dp)
                        Text(
                            stage.label,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            color = if (stage == growth.stage) Nature.Green else Nature.TextMuted,
                            fontWeight = if (stage == growth.stage) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            Text(
                "${profile.petName} grandit avec toi : chaque stade se débloque en restant sans tabac " +
                    "(1 semaine, 1 mois, 3 mois, 6 mois, 1 an).",
                style = MaterialTheme.typography.bodySmall,
                color = Nature.TextMuted,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
