package com.baptistemace.quitsmoking.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.baptistemace.quitsmoking.domain.MotivationPicker
import com.baptistemace.quitsmoking.domain.PetType
import com.baptistemace.quitsmoking.domain.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

/** Stockage local uniquement (DataStore) : aucune donnée ne quitte le téléphone. */
class ProfileRepository(private val context: Context) {

    private object Keys {
        val CIGS_PER_DAY = intPreferencesKey("cigarettes_per_day")
        val PACK_PRICE = doublePreferencesKey("pack_price")
        val CIGS_PER_PACK = intPreferencesKey("cigarettes_per_pack")
        val QUIT_MILLIS = longPreferencesKey("quit_epoch_millis")
        val PET = stringPreferencesKey("pet")
        val PET_NAME = stringPreferencesKey("pet_name")
        val SHOW_PHRASES = booleanPreferencesKey("show_launch_phrases")
        val RECENT_PHRASES = stringPreferencesKey("recent_phrases")
        val CELEBRATED_SAVINGS = intPreferencesKey("celebrated_savings_milestones")
    }

    val showLaunchPhrases: Flow<Boolean> = context.dataStore.data.map { it[Keys.SHOW_PHRASES] ?: true }

    suspend fun setShowLaunchPhrases(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_PHRASES] = enabled }
    }

    /** Nombre de paliers de la cagnotte déjà fêtés. */
    val celebratedSavings: Flow<Int> = context.dataStore.data.map { it[Keys.CELEBRATED_SAVINGS] ?: 0 }

    suspend fun setCelebratedSavings(count: Int) {
        context.dataStore.edit { it[Keys.CELEBRATED_SAVINGS] = count }
    }

    /** Tire une phrase en évitant les dernières affichées, et mémorise le tirage. */
    suspend fun nextPhraseIndex(count: Int): Int {
        var picked = 0
        context.dataStore.edit { p ->
            val recent = MotivationPicker.decode(p[Keys.RECENT_PHRASES])
            picked = MotivationPicker.pick(count, recent)
            p[Keys.RECENT_PHRASES] = MotivationPicker.encode(MotivationPicker.remember(recent, picked))
        }
        return picked
    }

    /** `null` tant que l'onboarding n'a pas été complété. */
    val profile: Flow<Profile?> = context.dataStore.data.map { p ->
        val quit = p[Keys.QUIT_MILLIS] ?: return@map null
        Profile(
            cigarettesPerDay = p[Keys.CIGS_PER_DAY] ?: 0,
            packPrice = p[Keys.PACK_PRICE] ?: 0.0,
            cigarettesPerPack = p[Keys.CIGS_PER_PACK] ?: 20,
            quitEpochMillis = quit,
            pet = PetType.fromName(p[Keys.PET]),
            petName = p[Keys.PET_NAME] ?: "",
        )
    }

    suspend fun save(profile: Profile) {
        context.dataStore.edit { p ->
            p[Keys.CIGS_PER_DAY] = profile.cigarettesPerDay
            p[Keys.PACK_PRICE] = profile.packPrice
            p[Keys.CIGS_PER_PACK] = profile.cigarettesPerPack
            p[Keys.QUIT_MILLIS] = profile.quitEpochMillis
            p[Keys.PET] = profile.pet.name
            p[Keys.PET_NAME] = profile.petName
        }
    }

    suspend fun resetQuitDate(nowMillis: Long) {
        context.dataStore.edit {
            it[Keys.QUIT_MILLIS] = nowMillis
            it[Keys.CELEBRATED_SAVINGS] = 0
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
