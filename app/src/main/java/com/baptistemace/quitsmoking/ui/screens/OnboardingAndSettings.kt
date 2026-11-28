package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.theme.Nature

@Composable
fun OnboardingScreen(onDone: (Profile) -> Unit) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ScreenTitle(
                "Bienvenue !",
                "Arrêter de fumer, c'est la meilleure décision. Configurons ton suivi : " +
                    "tout reste sur ton téléphone, sans compte ni publicité.",
            )
            Column(Modifier.padding(16.dp)) {
                ProfileForm(initial = null, submitLabel = "C'est parti !", onSubmit = onDone)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: Profile,
    showLaunchPhrases: Boolean,
    onShowLaunchPhrasesChange: (Boolean) -> Unit,
    onSave: (Profile) -> Unit,
    onResetAll: () -> Unit,
) {
    var saved by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenTitle("Réglages", "Modifie tes informations à tout moment.")
        Column(Modifier.padding(16.dp)) {
            ProfileForm(initial = profile, submitLabel = "Enregistrer") {
                onSave(it)
                saved = true
            }
            if (saved) {
                Text("Modifications enregistrées.", color = Nature.Green, modifier = Modifier.padding(top = 8.dp))
            }

            Text(
                "Motivation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Nature.GreenDark,
                modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
            )
            SectionCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = showLaunchPhrases,
                            role = Role.Switch,
                            onValueChange = onShowLaunchPhrasesChange,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Phrase au démarrage", fontWeight = FontWeight.Bold)
                        Text(
                            "Une phrase positive et un moment de respiration à chaque ouverture.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Nature.TextMuted,
                        )
                    }
                    Switch(
                        checked = showLaunchPhrases,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(checkedTrackColor = Nature.Green),
                    )
                }
            }

            Text(
                "À propos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Nature.GreenDark,
                modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
            )
            SectionCard {
                Text(
                    "Quit smoking est gratuit, sans publicité et fonctionne entièrement hors ligne : " +
                        "aucun compte, aucun pistage, aucune donnée envoyée sur Internet.\n\n$SOURCES_TEXT",
                    style = MaterialTheme.typography.bodySmall,
                    color = Nature.TextMuted,
                )
            }

            OutlinedButton(
                onClick = { confirmReset = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Nature.Danger),
                modifier = Modifier.padding(top = 20.dp, bottom = 24.dp),
            ) { Text("Effacer toutes mes données") }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Effacer toutes les données ?") },
            text = { Text("Ton profil et ton compagnon seront supprimés de ce téléphone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetAll()
                }) { Text("Effacer", color = Nature.Danger) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Annuler") } },
        )
    }
}
