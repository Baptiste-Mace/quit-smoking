package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetStageNames
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.pets.PetIllustration
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val GainedDateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRANCE)

/** Visionneuse plein écran des stades déjà gagnés : on glisse ← → de l'un à l'autre. */
@Composable
fun StageGallery(profile: Profile, current: PetStage, initial: PetStage, onDismiss: () -> Unit) {
    val gained = PetStage.entries.take(current.ordinal + 1)
    val pager = rememberPagerState(initialPage = initial.ordinal.coerceAtMost(current.ordinal)) { gained.size }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF43A047), Color(0xFFA5D6A7))))
                .safeDrawingPadding(),
        ) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Fermer", tint = Color.White)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${pager.currentPage + 1} / ${gained.size} gagnés",
                        color = Color.White,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                }
                HorizontalPager(pager, Modifier.weight(1f)) { page ->
                    StagePage(profile, gained[page])
                }
                Row(
                    Modifier.padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                        enabled = pager.currentPage > 0,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Stade précédent", tint = arrowTint(pager.currentPage > 0))
                    }
                    gained.indices.forEach { i ->
                        val on = i == pager.currentPage
                        Box(
                            Modifier
                                .height(8.dp)
                                .width(if (on) 20.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (on) Color.White else Color.White.copy(alpha = 0.45f)),
                        )
                    }
                    val hasNext = pager.currentPage < gained.lastIndex
                    IconButton(
                        onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                        enabled = hasNext,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Stade suivant", tint = arrowTint(hasNext))
                    }
                }
                Text(
                    "Glisse pour voir tes autres stades",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }
    }
}

private fun arrowTint(enabled: Boolean) = if (enabled) Color.White else Color.White.copy(alpha = 0.3f)

@Composable
private fun StagePage(profile: Profile, stage: PetStage) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(260.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            PetIllustration(profile.pet, stage, Modifier.size(230.dp))
        }
        Text(
            PetStageNames.of(profile.pet, stage),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp, bottom = 4.dp),
        )
        Text(
            "Stade ${stage.number} / ${PetStage.COUNT} · " +
                if (stage == PetStage.S01) "jour de l'arrêt" else "${stage.timeLabel} sans tabac",
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center,
        )
        val gainedOn = Instant.ofEpochMilli(profile.quitEpochMillis + stage.thresholdMillis)
            .atZone(ZoneId.systemDefault())
            .format(GainedDateFormat)
        Text(
            "🏅 Gagné le $gainedOn",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 14.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.2f))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}
