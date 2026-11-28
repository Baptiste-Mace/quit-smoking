package com.baptistemace.quitsmoking.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baptistemace.quitsmoking.domain.Emphasis
import com.baptistemace.quitsmoking.domain.PetGrowth
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.pets.PetIllustration

private const val BREATH_HALF_MS = 4_000

/** Écran plein écran affiché au lancement : phrase de motivation + respiration guidée. */
@Composable
fun MotivationSplash(profile: Profile, now: Long, phrase: String, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    val stage = PetGrowth.stageFor(now - profile.quitEpochMillis)
    val breath = rememberInfiniteTransition(label = "breath")
    val phase by breath.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(BREATH_HALF_MS, easing = LinearEasing), RepeatMode.Reverse),
        label = "phase",
    )
    // Lissage sinusoïdal pour un gonflement/dégonflement naturel.
    val eased = (1 - kotlin.math.cos(phase * Math.PI).toFloat()) / 2
    val inhaling by breath.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(BREATH_HALF_MS * 2, easing = { if (it < 0.5f) 0f else 1f }),
            RepeatMode.Restart,
        ),
        label = "inhaling",
    )

    val text = remember(phrase) {
        buildAnnotatedString {
            Emphasis.parse(phrase).forEach { seg ->
                if (seg.bold) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(seg.text) }
                else append(seg.text)
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B5E20), Color(0xFF43A047), Color(0xFFA5D6A7)),
                ),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClickLabel = "Continuer",
                onClick = onDismiss,
            )
            .padding(horizontal = 28.dp, vertical = 40.dp),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                Modifier
                    .padding(top = 24.dp)
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                PetIllustration(profile.pet, stage, Modifier.size(92.dp))
            }

            Text(
                text,
                color = Color.White,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(96.dp)
                            .scale(0.55f + 0.45f * eased)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                    )
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.85f)),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (inhaling > 0.5f) "Inspire…" else "Expire…",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    "Touchez pour continuer",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
