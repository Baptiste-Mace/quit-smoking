package com.baptistemace.quitsmoking.domain

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

/** Formatage des valeurs affichées (en français). */
object Formatters {
    private val FR = Locale.FRANCE

    fun money(amount: Double): String =
        NumberFormat.getCurrencyInstance(FR).apply {
            currency = java.util.Currency.getInstance("EUR")
        }.format(amount)

    fun integer(value: Double): String = NumberFormat.getIntegerInstance(FR).format(value.toLong())

    fun decimal(value: Double, digits: Int = 1): String =
        NumberFormat.getNumberInstance(FR).apply {
            minimumFractionDigits = digits
            maximumFractionDigits = digits
        }.format(value)

    /** « 3 j 4 h », « 5 h 12 min » ou « 12 min ». */
    fun lifeGained(minutes: Double): String {
        val total = minutes.roundToLong().coerceAtLeast(0)
        val days = total / (24 * 60)
        val hours = (total % (24 * 60)) / 60
        val mins = total % 60
        return when {
            days > 0 -> "$days j $hours h"
            hours > 0 -> "$hours h $mins min"
            else -> "$mins min"
        }
    }

    /** Grammes → « 840 g » ou « 1,2 kg ». */
    fun co2(grams: Double): String =
        if (grams < 1000) "${integer(grams)} g" else "${decimal(grams / 1000)} kg"

    /** Litres → « 74 L » ou « 1,2 m³ ». */
    fun water(liters: Double): String =
        if (liters < 1000) "${integer(liters)} L" else "${decimal(liters / 1000)} m³"

    /** Durée approximative lisible : « 3 jours », « 5 h », « 12 min ». */
    fun remaining(millis: Long): String {
        val p = DurationParts.of(millis)
        return when {
            p.days > 1 -> "${p.days} jours"
            p.days == 1L -> "1 jour ${p.hours} h"
            p.hours > 0 -> "${p.hours} h ${p.minutes} min"
            else -> "${p.minutes.coerceAtLeast(1)} min"
        }
    }
}
