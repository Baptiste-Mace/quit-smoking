package com.baptistemace.quitsmoking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.baptistemace.quitsmoking.ui.screens.AppRoot
import com.baptistemace.quitsmoking.ui.theme.QuitSmokingTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuitSmokingTheme {
                val state by viewModel.state.collectAsState()
                val launchDecided by viewModel.launchDecided.collectAsState()
                val launchPhrase by viewModel.launchPhrase.collectAsState()
                val showLaunchPhrases by viewModel.showLaunchPhrases.collectAsState()
                val celebratedSavings by viewModel.celebratedSavings.collectAsState()
                AppRoot(
                    state = state,
                    launchDecided = launchDecided,
                    launchPhrase = launchPhrase,
                    showLaunchPhrases = showLaunchPhrases,
                    onDismissPhrase = viewModel::dismissLaunchPhrase,
                    onRequestPhrase = viewModel::requestPhrase,
                    celebratedSavings = celebratedSavings,
                    onCelebratedSavings = viewModel::setCelebratedSavings,
                    onShowLaunchPhrasesChange = viewModel::setShowLaunchPhrases,
                    onSave = viewModel::save,
                    onRelapse = viewModel::relapse,
                    onResetAll = viewModel::resetAll,
                )
            }
        }
    }
}
