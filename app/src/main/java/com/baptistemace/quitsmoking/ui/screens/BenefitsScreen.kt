package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baptistemace.quitsmoking.domain.BenefitStatus
import com.baptistemace.quitsmoking.domain.Benefits
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.theme.Nature
import kotlin.math.roundToInt

@Composable
fun BenefitsScreen(profile: Profile, now: Long) {
    val elapsed = (now - profile.quitEpochMillis).coerceAtLeast(0L)
    val statuses = Benefits.statuses(elapsed)
    val achieved = statuses.count { it.achieved }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            ScreenTitle("Bienfaits", "$achieved / ${statuses.size} étapes atteintes")
        }
        items(statuses, key = { it.benefit.label }) { status ->
            BenefitRow(status, Modifier.padding(horizontal = 16.dp))
        }
        item {
            Text(
                SOURCES_TEXT,
                style = MaterialTheme.typography.bodySmall,
                color = Nature.TextMuted,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun BenefitRow(status: BenefitStatus, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 14.dp, end = 12.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(if (status.achieved) Nature.GreenMid else Color(0xFFDCEDC8)),
            contentAlignment = Alignment.Center,
        ) {
            if (status.achieved) {
                Icon(Icons.Filled.Check, contentDescription = "Atteint", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        SectionCard(Modifier.weight(1f)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        status.benefit.label,
                        fontWeight = FontWeight.Bold,
                        color = if (status.achieved) Nature.Green else Nature.Text,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        if (status.achieved) "Atteint" else "${(status.progress * 100).roundToInt()} %",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (status.achieved) Nature.GreenMid else Nature.TextMuted,
                    )
                }
                Text(
                    status.benefit.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Nature.TextMuted,
                    modifier = Modifier.padding(top = 4.dp),
                )
                if (!status.achieved) {
                    LinearProgressIndicator(
                        progress = { status.progress },
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Nature.GreenLight,
                        trackColor = Color(0xFFEEF5E6),
                    )
                }
            }
        }
    }
}
