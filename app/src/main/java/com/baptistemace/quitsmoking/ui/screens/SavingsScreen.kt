package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.baptistemace.quitsmoking.domain.Formatters
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.domain.Savings
import com.baptistemace.quitsmoking.domain.SavingsMilestone
import com.baptistemace.quitsmoking.ui.theme.Nature
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MilestoneDateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRANCE)
private val Gold = Color(0xFFFFB300)
private val GoldLight = Color(0xFFFFF8E1)
private val Locked = Color(0xFFF2F2F2)

private fun euros(amount: Int) = "${Formatters.integer(amount.toDouble())} €"

private fun milestoneDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(MilestoneDateFormat)

/** Désature et estompe le contenu (emoji compris) tant que le palier n'est pas atteint. */
private fun Modifier.greyedOut(enabled: Boolean): Modifier = if (!enabled) this else drawWithCache {
    val paint = Paint().apply {
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        alpha = 0.4f
    }
    onDrawWithContent {
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), paint)
            drawContent()
            canvas.restore()
        }
    }
}

/** Montant qui défile de 0 à sa valeur à l'ouverture, puis suit le compteur en direct. */
@Composable
private fun animatedMoney(money: Double): Double {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, tween(1_400, easing = FastOutSlowInEasing)) }
    return money * anim.value
}

@Composable
fun SavingsCard(profile: Profile, money: Double, packs: Double, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val progress = Savings.progress(money)
    SectionCard(modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick)) {
        Column(Modifier.fillMaxWidth()) {
            Text("Argent économisé", style = MaterialTheme.typography.labelMedium, color = Nature.TextMuted)
            Text(
                Formatters.money(animatedMoney(money)),
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Nature.Green,
            )
            Text(
                "${Formatters.decimal(packs)} paquets non achetés",
                style = MaterialTheme.typography.bodySmall,
                color = Nature.TextMuted,
            )
            val next = progress.next
            if (next != null) {
                Text(
                    "Prochain palier : ${euros(next.amount)} ${next.emoji} ${next.item.lowercase(Locale.FRANCE)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 10.dp),
                )
                MoneyBar(progress.progress, Modifier.padding(vertical = 6.dp))
                val daily = Savings.perDay(profile)
                Text(
                    "encore ${Formatters.money(progress.remaining)}" +
                        if (daily > 0) " · dans ≈ ${Formatters.integer(progress.remaining / daily)} jours" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Nature.TextMuted,
                )
            } else {
                Text(
                    "Tous les paliers sont atteints, bravo !",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Savings.milestones.forEachIndexed { i, m ->
                    val reached = i < progress.reachedCount
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .greyedOut(!reached)
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (reached) GoldLight else Locked)
                                .border(2.dp, if (reached) Gold else Color(0xFFDDDDDD), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text(m.emoji, fontSize = 20.sp) }
                        Text(
                            euros(m.amount),
                            fontSize = 10.sp,
                            color = Nature.TextMuted,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
            Text(
                "Touche pour voir ta cagnotte",
                style = MaterialTheme.typography.bodySmall,
                color = Nature.GreenMid,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun MoneyBar(progress: Float, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = Nature.GreenLight,
        trackColor = Color(0xFFEEF5E6),
    )
}

/** Écran plein écran « Ma cagnotte » : les 6 paliers avec leur date (gagnée ou estimée). */
@Composable
fun SavingsScreen(profile: Profile, money: Double, onDismiss: () -> Unit) {
    val progress = Savings.progress(money)
    val daily = Savings.perDay(profile)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(HeroGradient)
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 8.dp, top = 8.dp, bottom = 20.dp),
            ) {
                Column(Modifier.padding(top = 12.dp)) {
                    Text("Ma cagnotte", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
                    Text(
                        Formatters.money(animatedMoney(money)),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "+ ${Formatters.money(daily)} par jour · + ${Formatters.money(daily * 30)} par mois",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Filled.Close, contentDescription = "Fermer", tint = Color.White)
                }
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(Savings.milestones) { i, m ->
                    MilestoneRow(
                        profile, m,
                        reached = i < progress.reachedCount,
                        barProgress = if (i == progress.reachedCount) progress.progress else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(profile: Profile, m: SavingsMilestone, reached: Boolean, barProgress: Float?) {
    val at = Savings.reachedAtMillis(profile, m)
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .greyedOut(!reached)
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (reached) GoldLight else Locked),
                contentAlignment = Alignment.Center,
            ) { Text(m.emoji, fontSize = 30.sp) }
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
            ) {
                Text(
                    "${euros(m.amount)} · ${m.item}",
                    fontWeight = FontWeight.Bold,
                    color = if (reached) Nature.Text else Nature.TextMuted,
                )
                Text(
                    when {
                        at == null -> "Indique le prix du paquet dans les réglages"
                        reached -> "Gagné le ${milestoneDate(at)}"
                        else -> "Vers le ${milestoneDate(at)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Nature.TextMuted,
                )
                if (barProgress != null) MoneyBar(barProgress, Modifier.padding(top = 8.dp))
            }
            if (reached) {
                Icon(Icons.Filled.Check, contentDescription = "Atteint", tint = Nature.GreenMid)
            }
        }
    }
}

/** Célébration affichée une seule fois quand un nouveau palier est franchi. */
@Composable
fun SavingsCelebration(milestone: SavingsMilestone, onOpen: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text("🎉 ${milestone.emoji}", fontSize = 40.sp) },
        title = { Text("${euros(milestone.amount)} économisés !", textAlign = TextAlign.Center) },
        text = {
            Text(
                "De quoi t'offrir ${milestone.item.replaceFirstChar { it.lowercase() }}. " +
                    "Cet argent, c'est le tien : bravo, continue comme ça !",
                textAlign = TextAlign.Center,
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Merci !") } },
        dismissButton = { TextButton(onClick = onOpen) { Text("Voir ma cagnotte") } },
    )
}
