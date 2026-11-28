package com.baptistemace.quitsmoking.domain

import kotlin.random.Random

/**
 * Choix de la phrase affichée au lancement : tirage aléatoire en évitant
 * les [DEFAULT_AVOID] dernières phrases montrées.
 */
object MotivationPicker {
    const val DEFAULT_AVOID = 10

    fun pick(count: Int, recent: List<Int>, random: Random = Random.Default, avoid: Int = DEFAULT_AVOID): Int {
        require(count > 0) { "count must be > 0" }
        // On garde toujours au moins une phrase candidate, même si la liste est courte.
        val window = avoid.coerceIn(0, count - 1)
        val excluded = recent.filter { it in 0 until count }.takeLast(window).toSet()
        val candidates = (0 until count).filterNot { it in excluded }
        return candidates[random.nextInt(candidates.size)]
    }

    fun remember(recent: List<Int>, picked: Int, avoid: Int = DEFAULT_AVOID): List<Int> =
        (recent.filterNot { it == picked } + picked).takeLast(avoid)

    fun encode(recent: List<Int>): String = recent.joinToString(",")

    fun decode(raw: String?): List<Int> =
        raw.orEmpty().split(',').mapNotNull { it.trim().toIntOrNull() }
}

/** Découpe « Tu n'abandonnes *rien*. » en segments, ceux entre astérisques étant mis en gras. */
object Emphasis {
    data class Segment(val text: String, val bold: Boolean)

    fun parse(text: String): List<Segment> =
        text.split('*').mapIndexedNotNull { i, part ->
            if (part.isEmpty()) null else Segment(part, bold = i % 2 == 1)
        }
}
