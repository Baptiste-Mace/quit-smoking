package com.baptistemace.quitsmoking

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.baptistemace.quitsmoking.data.ProfileRepository
import com.baptistemace.quitsmoking.domain.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppState {
    data object Loading : AppState
    data object Onboarding : AppState
    data class Ready(val profile: Profile) : AppState
}

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = ProfileRepository(app)
    private val phrases: Array<String> = app.resources.getStringArray(R.array.motivation_phrases)

    val state: StateFlow<AppState> = repository.profile
        .map { if (it == null) AppState.Onboarding else AppState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppState.Loading)

    val showLaunchPhrases: StateFlow<Boolean> = repository.showLaunchPhrases
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /** `null` tant que la valeur n'est pas lue (évite une fausse célébration au démarrage). */
    val celebratedSavings: StateFlow<Int?> = repository.celebratedSavings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _launchPhrase = MutableStateFlow<String?>(null)

    /** Phrase du jour à afficher en plein écran, `null` une fois fermée. */
    val launchPhrase: StateFlow<String?> = _launchPhrase.asStateFlow()

    private val _launchDecided = MutableStateFlow(false)

    /** Vrai une fois qu'on sait s'il faut afficher la phrase (évite un flash de l'accueil). */
    val launchDecided: StateFlow<Boolean> = _launchDecided.asStateFlow()

    init {
        // Une seule fois par lancement, et jamais pendant l'onboarding.
        viewModelScope.launch {
            val first = state.first { it != AppState.Loading }
            if (first is AppState.Ready && repository.showLaunchPhrases.first() && phrases.isNotEmpty()) {
                _launchPhrase.value = phrases[repository.nextPhraseIndex(phrases.size)]
            }
            _launchDecided.value = true
        }
    }

    /** Phrase à la demande, même si les phrases au lancement sont désactivées. */
    fun requestPhrase() {
        if (phrases.isEmpty()) return
        viewModelScope.launch { _launchPhrase.value = phrases[repository.nextPhraseIndex(phrases.size)] }
    }

    fun setCelebratedSavings(count: Int) {
        viewModelScope.launch { repository.setCelebratedSavings(count) }
    }

    fun dismissLaunchPhrase() {
        _launchPhrase.value = null
    }

    fun setShowLaunchPhrases(enabled: Boolean) {
        viewModelScope.launch { repository.setShowLaunchPhrases(enabled) }
    }

    fun save(profile: Profile) {
        viewModelScope.launch { repository.save(profile) }
    }

    fun relapse() {
        viewModelScope.launch { repository.resetQuitDate(System.currentTimeMillis()) }
    }

    fun resetAll() {
        viewModelScope.launch { repository.clear() }
    }
}
