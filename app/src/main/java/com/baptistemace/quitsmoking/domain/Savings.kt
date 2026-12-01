package com.baptistemace.quitsmoking.domain

import kotlin.math.max

/** Palier de la cagnotte : ce que l'argent économisé permettrait de s'offrir. */
data class SavingsMilestone(val amount: Int, val emoji: String, val item: String)

/** Avancement vers le prochain palier (`next == null` : tous les paliers sont atteints). */
data class SavingsProgress(
    val reachedCount: Int,
    val next: SavingsMilestone?,
    val progress: Float,
    val remaining: Double,
)

object Savings {
    val milestones: List<SavingsMilestone> = listOf(
        SavingsMilestone(100, "🍽️", "Un bon resto"),
        SavingsMilestone(500, "🚲", "Un vélo"),
        SavingsMilestone(1_000, "📱", "Un smartphone"),
        SavingsMilestone(5_000, "✈️", "Un voyage au Japon"),
        SavingsMilestone(10_000, "🚗", "Une voiture d'occasion"),
        SavingsMilestone(50_000, "🏡", "Un apport pour une maison"),
    )

    fun perDay(profile: Profile): Double =
        if (profile.cigarettesPerPack > 0) {
            max(0, profile.cigarettesPerDay) * profile.packPrice / profile.cigarettesPerPack
        } else {
            0.0
        }

    fun reachedCount(money: Double): Int = milestones.count { money >= it.amount }

    fun progress(money: Double): SavingsProgress {
        val reached = reachedCount(money)
        val next = milestones.getOrNull(reached) ?: return SavingsProgress(reached, null, 1f, 0.0)
        val from = milestones.getOrNull(reached - 1)?.amount ?: 0
        val p = ((money - from) / (next.amount - from)).toFloat().coerceIn(0f, 1f)
        return SavingsProgress(reached, next, p, next.amount - money)
    }

    /** Instant (passé ou estimé) où le palier est atteint ; `null` si rien n'est économisé par jour. */
    fun reachedAtMillis(profile: Profile, milestone: SavingsMilestone): Long? {
        val daily = perDay(profile)
        if (daily <= 0.0) return null
        return profile.quitEpochMillis + (milestone.amount / daily * QuitCalculator.MILLIS_PER_DAY).toLong()
    }
}
