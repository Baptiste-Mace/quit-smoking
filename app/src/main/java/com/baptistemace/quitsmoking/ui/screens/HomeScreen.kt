package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baptistemace.quitsmoking.domain.DurationParts
import com.baptistemace.quitsmoking.domain.Formatters
import com.baptistemace.quitsmoking.domain.PetGrowth
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetStageNames
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.domain.QuitCalculator
import com.baptistemace.quitsmoking.domain.Savings
import com.baptistemace.quitsmoking.ui.theme.Nature

/** Actions de l'accueil : phrase à la demande et paliers de la cagnotte déjà fêtés. */
class HomeActions(
    val onRequestPhrase: () -> Unit,
    /** `null` tant que la valeur persistée n'est pas chargée. */
    val celebratedSavings: Int?,
    val onCelebratedSavings: (Int) -> Unit,
)

@Composable
fun HomeScreen(profile: Profile, now: Long, onRelapse: () -> Unit, actions: HomeActions) {
    val stats = QuitCalculator.stats(profile, now)
    val parts = DurationParts.of(stats.elapsedMillis)
    val growth = PetGrowth.progress(stats.elapsedMillis)
    var confirmRelapse by remember { mutableStateOf(false) }
    var showSavings by rememberSaveable { mutableStateOf(false) }
    val reachedSavings = Savings.reachedCount(stats.moneySaved)
    val celebrated = actions.celebratedSavings
    LaunchedEffect(reachedSavings, celebrated) {
        // Après un « J'ai craqué » ou une baisse du prix, on ne refête pas d'anciens paliers.
        if (celebrated != null && reachedSavings < celebrated) actions.onCelebratedSavings(reachedSavings)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Hero(bottomPadding = 72.dp) {
            Column {
                Text("Libre depuis", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
                Text(
                    "${parts.days} j ${parts.hours} h ${parts.minutes} min",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "${parts.seconds} s · depuis le ${formatQuitDate(profile.quitEpochMillis)}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                )
                Surface(
                    onClick = actions.onRequestPhrase,
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.2f),
                    contentColor = Color.White,
                    modifier = Modifier.padding(top = 14.dp),
                ) {
                    Text(
                        "🌿 J'ai besoin d'une phrase",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
        Column(
            Modifier
                .offset(y = (-56).dp)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PetAvatar(profile.pet, growth.stage, 136.dp)
            Text(
                profile.petName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                "${PetStageNames.of(profile.pet, growth.stage)} · stade ${growth.stage.number}/${PetStage.COUNT}",
                style = MaterialTheme.typography.bodyMedium,
                color = Nature.TextMuted,
            )
            StageProgressBar(growth, profile.pet, Modifier.padding(horizontal = 24.dp, vertical = 10.dp))

            Spacer(Modifier.height(6.dp))
            val packs = if (profile.cigarettesPerPack > 0) stats.cigarettesAvoided / profile.cigarettesPerPack else 0.0
            SavingsCard(profile, stats.moneySaved, packs, onClick = { showSavings = true })
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    "Cigarettes évitées", Formatters.integer(stats.cigarettesAvoided),
                    "${profile.cigarettesPerDay} par jour avant", Modifier.weight(1f),
                )
                StatCard(
                    "Vie gagnée", Formatters.lifeGained(stats.lifeGainedMinutes),
                    "≈ 20 min par cigarette", Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            StatCard(
                "CO₂ évités", Formatters.co2(stats.co2Grams),
                "+ ${Formatters.water(stats.waterLiters)} d'eau préservés",
            )

            Spacer(Modifier.height(20.dp))
            OutlinedButton(
                onClick = { confirmRelapse = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Nature.Danger),
            ) { Text("J'ai craqué") }

            Text(
                SOURCES_TEXT,
                style = MaterialTheme.typography.bodySmall,
                color = Nature.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp, start = 8.dp, end = 8.dp),
            )
        }
    }

    if (showSavings) {
        SavingsScreen(profile, stats.moneySaved, onDismiss = { showSavings = false })
    }

    if (celebrated != null && reachedSavings > celebrated) {
        val markCelebrated = { actions.onCelebratedSavings(reachedSavings) }
        SavingsCelebration(
            Savings.milestones[reachedSavings - 1],
            onOpen = {
                markCelebrated()
                showSavings = true
            },
            onDismiss = markCelebrated,
        )
    }

    if (confirmRelapse) {
        AlertDialog(
            onDismissRequest = { confirmRelapse = false },
            title = { Text("Remettre le compteur à zéro ?") },
            text = {
                Text(
                    "Pas de panique : un faux pas fait partie du chemin. Le compteur repartira " +
                        "de maintenant et ${profile.petName} redeviendra bébé. Tu peux y arriver !",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRelapse = false
                    onRelapse()
                }) { Text("Recommencer", color = Nature.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRelapse = false }) { Text("Annuler") }
            },
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Column(Modifier.fillMaxWidth()) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = Nature.TextMuted)
            Text(
                value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Nature.Green,
                modifier = Modifier.padding(vertical = 4.dp),
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Nature.TextMuted)
        }
    }
}
