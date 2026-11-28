package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baptistemace.quitsmoking.domain.Formatters
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetStageNames
import com.baptistemace.quitsmoking.domain.PetType
import com.baptistemace.quitsmoking.domain.StageProgress
import com.baptistemace.quitsmoking.ui.pets.PetIllustration
import com.baptistemace.quitsmoking.ui.pets.PetImages
import com.baptistemace.quitsmoking.ui.theme.Nature
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val HeroGradient = Brush.verticalGradient(listOf(Nature.Green, Nature.GreenMid, Nature.GreenLight))

private val QuitDateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy 'à' HH'h'mm", Locale.FRANCE)

fun formatQuitDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(QuitDateFormat)

/** Bandeau vert en dégradé en haut des écrans. */
@Composable
fun Hero(modifier: Modifier = Modifier, bottomPadding: Dp = 24.dp, content: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(HeroGradient)
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = bottomPadding),
    ) { content() }
}

@Composable
fun ScreenTitle(title: String, subtitle: String? = null) {
    Hero {
        Column {
            Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
            }
        }
    }
}

/** Avatar rond de l'animal avec bordure blanche. */
@Composable
fun PetAvatar(pet: PetType, stage: PetStage, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(if (PetImages.has(pet)) Color.White else Nature.Mint)
            .border(4.dp, Color.White, CircleShape)
            .padding(if (PetImages.has(pet)) size / 20 else size / 12),
        contentAlignment = Alignment.Center,
    ) {
        PetIllustration(pet, stage)
    }
}

@Composable
fun StageProgressBar(progress: StageProgress, pet: PetType, modifier: Modifier = Modifier) {
    Column(modifier) {
        LinearProgressIndicator(
            progress = { progress.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = Nature.GreenMid,
            trackColor = Color(0xFFDCEDC8),
        )
        val next = progress.next
        Text(
            if (next == null) {
                "Stade maximum atteint, bravo !"
            } else {
                "Prochain stade : « ${PetStageNames.of(pet, next)} » dans " +
                    "${Formatters.remaining(progress.remainingMillis)} (${next.timeLabel})"
            },
            style = MaterialTheme.typography.bodySmall,
            color = Nature.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        )
    }
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}

const val SOURCES_TEXT =
    "Sources : vie gagnée ≈ 20 min par cigarette évitée (étude UCL, 2024) ; " +
        "≈ 14 g de CO₂e et ≈ 3,7 L d'eau par cigarette (OMS, « Tobacco: poisoning our planet », 2022) ; " +
        "bienfaits selon l'OMS et Tabac Info Service. Valeurs indicatives, ne remplacent pas un avis médical. " +
        "Besoin d'aide ? Tabac Info Service : 39 89 (service gratuit + coût d'un appel)."
