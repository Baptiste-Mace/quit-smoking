package com.baptistemace.quitsmoking.domain

/** Les 6 compagnons proposés à l'onboarding. */
enum class PetType(val label: String) {
    CAT("Chat"),
    DOG("Chien"),
    PANDA("Panda"),
    FISH("Poisson"),
    NEWT("Triton"),
    HEN("Poule");

    companion object {
        fun fromName(name: String?): PetType = entries.firstOrNull { it.name == name } ?: CAT
    }
}

/** Stades de croissance de l'animal, avec le nombre de jours sans tabac requis. */
enum class PetStage(val label: String, val days: Int) {
    BABY("Bébé", 0),
    ONE_WEEK("1 semaine", 7),
    ONE_MONTH("1 mois", 30),
    THREE_MONTHS("3 mois", 90),
    SIX_MONTHS("6 mois", 180),
    ONE_YEAR("1 an", 365);

    val thresholdMillis: Long get() = days * QuitCalculator.MILLIS_PER_DAY
}

data class StageProgress(
    val stage: PetStage,
    val next: PetStage?,
    /** Progression vers le stade suivant, entre 0 et 1 (1 au stade final). */
    val progress: Float,
    /** Temps restant avant le stade suivant (0 au stade final). */
    val remainingMillis: Long,
)

object PetGrowth {
    fun stageFor(elapsedMillis: Long): PetStage =
        PetStage.entries.last { elapsedMillis >= it.thresholdMillis }

    fun progress(elapsedMillis: Long): StageProgress {
        val elapsed = elapsedMillis.coerceAtLeast(0L)
        val stage = stageFor(elapsed)
        val next = PetStage.entries.getOrNull(stage.ordinal + 1)
            ?: return StageProgress(stage, null, 1f, 0L)
        val span = (next.thresholdMillis - stage.thresholdMillis).toFloat()
        val done = (elapsed - stage.thresholdMillis).toFloat()
        return StageProgress(
            stage = stage,
            next = next,
            progress = (done / span).coerceIn(0f, 1f),
            remainingMillis = next.thresholdMillis - elapsed,
        )
    }
}
