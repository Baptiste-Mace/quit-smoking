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

/**
 * Les 15 stades de croissance de l'animal, avec la durée sans tabac requise.
 * Les noms affichés dépendent de l'animal : voir [PetStageNames].
 */
enum class PetStage(val thresholdMillis: Long, val timeLabel: String) {
    S01(0L, "0"),
    S02(24 * H, "24 h"),
    S03(72 * H, "72 h"),
    S04(7 * D, "1 sem."),
    S05(14 * D, "2 sem."),
    S06(30 * D, "1 mois"),
    S07(60 * D, "2 mois"),
    S08(90 * D, "3 mois"),
    S09(180 * D, "6 mois"),
    S10(270 * D, "9 mois"),
    S11(365 * D, "1 an"),
    S12(2 * 365 * D, "2 ans"),
    S13(5 * 365 * D, "5 ans"),
    S14(10 * 365 * D, "10 ans"),
    S15(15 * 365 * D, "15 ans");

    /** Numéro du stade, de 1 à [COUNT]. */
    val number: Int get() = ordinal + 1

    companion object {
        val COUNT: Int get() = entries.size
    }
}

private const val H = QuitCalculator.MILLIS_PER_HOUR
private const val D = QuitCalculator.MILLIS_PER_DAY

/** Noms des stades, propres à chaque animal (un par illustration). */
object PetStageNames {
    private val BY_PET: Map<PetType, List<String>> = mapOf(
        PetType.CAT to listOf(
            "Enfumé", "Réveil", "Couleurs", "Pousse", "Joueur", "Oreilles-feuilles", "Bondissant",
            "Fleuri", "Feuillu", "Lynx", "Crinière", "Écorce", "Gardien", "Sage", "Esprit ailé",
        ),
        PetType.FISH to listOf(
            "Enfumé", "Réveil", "Pousse", "Éclaboussure", "Nénuphar", "Lotus", "Joyeux", "Vague",
            "Dragonnet", "Perle de jade", "Cornes d’or", "Serpentin", "Perle des flots",
            "Dragon des vagues", "Dragon céleste",
        ),
        PetType.DOG to listOf(
            "Enfumé", "Réveil", "Couleurs", "Pousse", "Joueur", "Collier de feuilles", "Liane fleurie",
            "Lueur", "Souffle vert", "Loup roux", "Couronne fleurie", "Écorce", "Gardien",
            "Hurleur", "Esprit étoilé",
        ),
        PetType.PANDA to listOf(
            "Enfumé", "Réveil", "Petit panda", "Premier bambou", "Gourmand", "Croqueur",
            "Bâton de bambou", "Fleur", "Kung-fu", "Moine", "Armure de bambou", "Méditation",
            "Couronne de feuilles", "Anneau de jade", "Sage céleste",
        ),
        PetType.NEWT to listOf(
            "Enfumé", "Réveil", "Couleurs", "Pousse", "Nénuphar", "Grand nénuphar", "Crête",
            "Taches dorées", "Lotus", "Rocher", "Ailes de fée", "Cristal", "Couronne de feuilles",
            "Cascade", "Esprit irisé",
        ),
        PetType.HEN to listOf(
            "Œuf enfumé", "Fissure", "Éclosion", "Pousse", "Poussin", "Ailes vertes", "Plumes claires",
            "Poule rousse", "Envol", "Tourbillon vert", "Flamboyante", "Plumes-feuilles", "Esprit vert",
            "Soleil", "Phénix céleste",
        ),
    )

    fun of(pet: PetType, stage: PetStage): String = BY_PET.getValue(pet)[stage.ordinal]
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
    private const val MIN_IMAGE_SCALE = 0.62f

    /** Taille relative de l'illustration selon le stade : 62 % au stade 1, 100 % au stade 15. */
    fun imageScale(stage: PetStage): Float =
        MIN_IMAGE_SCALE + (1f - MIN_IMAGE_SCALE) * stage.ordinal / (PetStage.COUNT - 1)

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
