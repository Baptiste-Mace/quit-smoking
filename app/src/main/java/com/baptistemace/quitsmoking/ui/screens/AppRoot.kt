package com.baptistemace.quitsmoking.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.baptistemace.quitsmoking.AppState
import com.baptistemace.quitsmoking.domain.Profile
import com.baptistemace.quitsmoking.ui.theme.Nature
import kotlinx.coroutines.delay

private enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Accueil", Icons.Filled.Home),
    BENEFITS("Bienfaits", Icons.Filled.Favorite),
    PET("Animal", Icons.Filled.Face),
    SETTINGS("Réglages", Icons.Filled.Settings),
}

@Composable
fun AppRoot(
    state: AppState,
    launchDecided: Boolean,
    launchPhrase: String?,
    showLaunchPhrases: Boolean,
    onDismissPhrase: () -> Unit,
    onRequestPhrase: () -> Unit,
    celebratedSavings: Int?,
    onCelebratedSavings: (Int) -> Unit,
    onShowLaunchPhrasesChange: (Boolean) -> Unit,
    onSave: (Profile) -> Unit,
    onRelapse: () -> Unit,
    onResetAll: () -> Unit,
) {
    when (state) {
        AppState.Loading -> Box(Modifier.fillMaxSize())
        AppState.Onboarding -> OnboardingScreen(onDone = onSave)
        is AppState.Ready -> when {
            !launchDecided -> Box(Modifier.fillMaxSize())
            launchPhrase != null ->
                MotivationSplash(state.profile, System.currentTimeMillis(), launchPhrase, onDismissPhrase)
            else -> MainScaffold(
                state.profile, showLaunchPhrases, onShowLaunchPhrasesChange, onSave, onRelapse, onResetAll,
                HomeActions(onRequestPhrase, celebratedSavings, onCelebratedSavings),
            )
        }
    }
}

@Composable
private fun MainScaffold(
    profile: Profile,
    showLaunchPhrases: Boolean,
    onShowLaunchPhrasesChange: (Boolean) -> Unit,
    onSave: (Profile) -> Unit,
    onRelapse: () -> Unit,
    onResetAll: () -> Unit,
    homeActions: HomeActions,
) {
    var tab by rememberSaveable { mutableIntStateOf(Tab.HOME.ordinal) }
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000)
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t.ordinal,
                        onClick = { tab = t.ordinal },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Nature.Green,
                            selectedTextColor = Nature.Green,
                            indicatorColor = Nature.Mint,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (Tab.entries[tab]) {
                Tab.HOME -> HomeScreen(profile, now, onRelapse, homeActions)
                Tab.BENEFITS -> BenefitsScreen(profile, now)
                Tab.PET -> PetScreen(profile, now)
                Tab.SETTINGS -> SettingsScreen(
                    profile, showLaunchPhrases, onShowLaunchPhrasesChange, onSave, onResetAll,
                )
            }
        }
    }
}
