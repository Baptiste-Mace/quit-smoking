package com.baptistemace.quitsmoking.domain

import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_DAY
import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_HOUR
import com.baptistemace.quitsmoking.domain.QuitCalculator.MILLIS_PER_MINUTE

/**
 * Bienfaits de l'arrêt du tabac selon le temps écoulé.
 * Sources : OMS (« Health benefits of smoking cessation ») et Tabac Info Service.
 * Conventions : 1 mois = 30 jours, 1 an = 365 jours.
 */
data class Benefit(val label: String, val afterMillis: Long, val description: String)

data class BenefitStatus(val benefit: Benefit, val achieved: Boolean, val progress: Float)

object Benefits {
    val all: List<Benefit> = listOf(
        Benefit("20 minutes", 20 * MILLIS_PER_MINUTE,
            "La tension artérielle et le rythme cardiaque reviennent à la normale."),
        Benefit("8 heures", 8 * MILLIS_PER_HOUR,
            "Le taux de monoxyde de carbone dans le sang diminue de moitié et l'oxygénation des cellules redevient normale."),
        Benefit("24 heures", MILLIS_PER_DAY,
            "Le risque d'infarctus commence déjà à diminuer. Les poumons commencent à éliminer le mucus et les résidus de fumée."),
        Benefit("48 heures", 2 * MILLIS_PER_DAY,
            "Le goût et l'odorat s'améliorent. Les terminaisons nerveuses commencent à se régénérer."),
        Benefit("72 heures", 3 * MILLIS_PER_DAY,
            "Respirer devient plus facile : les bronches se relâchent. On se sent plus énergique."),
        Benefit("2 semaines", 14 * MILLIS_PER_DAY,
            "La circulation sanguine s'améliore et marcher devient plus facile."),
        Benefit("1 mois", 30 * MILLIS_PER_DAY,
            "La toux et la fatigue diminuent, on récupère du souffle."),
        Benefit("3 mois", 90 * MILLIS_PER_DAY,
            "La fonction pulmonaire s'améliore nettement (jusqu'à 30 %)."),
        Benefit("1 an", 365 * MILLIS_PER_DAY,
            "Le risque d'infarctus du myocarde est réduit de moitié par rapport à un fumeur."),
        Benefit("5 ans", 5 * 365 * MILLIS_PER_DAY,
            "Le risque d'AVC rejoint celui d'un non-fumeur. Le risque de cancers de la bouche, de la gorge, de l'œsophage et de la vessie est réduit de moitié."),
        Benefit("10 ans", 10 * 365 * MILLIS_PER_DAY,
            "Le risque de cancer du poumon est réduit de moitié par rapport à celui d'un fumeur."),
        Benefit("15 ans", 15 * 365 * MILLIS_PER_DAY,
            "Le risque de maladie coronarienne est identique à celui d'un non-fumeur."),
    )

    fun statuses(elapsedMillis: Long): List<BenefitStatus> {
        val elapsed = elapsedMillis.coerceAtLeast(0L)
        return all.map { b ->
            BenefitStatus(
                benefit = b,
                achieved = elapsed >= b.afterMillis,
                progress = (elapsed.toDouble() / b.afterMillis).coerceIn(0.0, 1.0).toFloat(),
            )
        }
    }

    fun achievedCount(elapsedMillis: Long): Int = all.count { elapsedMillis >= it.afterMillis }
}
