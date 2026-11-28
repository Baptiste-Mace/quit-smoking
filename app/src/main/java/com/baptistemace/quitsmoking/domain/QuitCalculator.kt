package com.baptistemace.quitsmoking.domain

import kotlin.math.max

/** Données saisies par l'utilisateur à l'onboarding (modifiables dans Réglages). */
data class Profile(
    val cigarettesPerDay: Int,
    val packPrice: Double,
    val cigarettesPerPack: Int,
    val quitEpochMillis: Long,
    val pet: PetType,
    val petName: String,
)

/** Statistiques calculées à un instant donné. */
data class QuitStats(
    val elapsedMillis: Long,
    val cigarettesAvoided: Double,
    val moneySaved: Double,
    val lifeGainedMinutes: Double,
    val co2Grams: Double,
    val waterLiters: Double,
)

object QuitCalculator {
    const val MILLIS_PER_MINUTE = 60_000L
    const val MILLIS_PER_HOUR = 60 * MILLIS_PER_MINUTE
    const val MILLIS_PER_DAY = 24 * MILLIS_PER_HOUR

    /** Étude UCL 2024 (Jackson et al., Addiction) : ≈ 20 min de vie perdues par cigarette. */
    const val LIFE_MINUTES_PER_CIGARETTE = 20.0

    /** OMS 2022, « Tobacco: poisoning our planet » : ≈ 14 g CO₂e par cigarette. */
    const val CO2_GRAMS_PER_CIGARETTE = 14.0

    /** OMS 2022, « Tobacco: poisoning our planet » : ≈ 3,7 L d'eau par cigarette. */
    const val WATER_LITERS_PER_CIGARETTE = 3.7

    fun stats(profile: Profile, nowMillis: Long): QuitStats {
        val elapsed = max(0L, nowMillis - profile.quitEpochMillis)
        val days = elapsed.toDouble() / MILLIS_PER_DAY
        val avoided = days * max(0, profile.cigarettesPerDay)
        val pricePerCigarette =
            if (profile.cigarettesPerPack > 0) profile.packPrice / profile.cigarettesPerPack else 0.0
        return QuitStats(
            elapsedMillis = elapsed,
            cigarettesAvoided = avoided,
            moneySaved = avoided * pricePerCigarette,
            lifeGainedMinutes = avoided * LIFE_MINUTES_PER_CIGARETTE,
            co2Grams = avoided * CO2_GRAMS_PER_CIGARETTE,
            waterLiters = avoided * WATER_LITERS_PER_CIGARETTE,
        )
    }
}

/** Décomposition d'une durée en jours / heures / minutes / secondes. */
data class DurationParts(val days: Long, val hours: Long, val minutes: Long, val seconds: Long) {
    companion object {
        fun of(millis: Long): DurationParts {
            val m = max(0L, millis)
            return DurationParts(
                days = m / QuitCalculator.MILLIS_PER_DAY,
                hours = (m % QuitCalculator.MILLIS_PER_DAY) / QuitCalculator.MILLIS_PER_HOUR,
                minutes = (m % QuitCalculator.MILLIS_PER_HOUR) / QuitCalculator.MILLIS_PER_MINUTE,
                seconds = (m % QuitCalculator.MILLIS_PER_MINUTE) / 1000,
            )
        }
    }
}
