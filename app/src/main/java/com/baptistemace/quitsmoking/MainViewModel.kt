package com.baptistemace.quitsmoking

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.baptistemace.quitsmoking.data.ProfileRepository
import com.baptistemace.quitsmoking.domain.Profile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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

    val state: StateFlow<AppState> = repository.profile
        .map { if (it == null) AppState.Onboarding else AppState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppState.Loading)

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
