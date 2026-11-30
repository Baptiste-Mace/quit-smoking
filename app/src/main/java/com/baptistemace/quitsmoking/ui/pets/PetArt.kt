package com.baptistemace.quitsmoking.ui.pets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.baptistemace.quitsmoking.domain.PetGrowth
import com.baptistemace.quitsmoking.domain.PetStage
import com.baptistemace.quitsmoking.domain.PetType
import androidx.compose.ui.res.painterResource

/**
 * Illustration d'un animal à un stade donné : image dédiée si l'animal en a ([PetImages]),
 * sinon dessin vectoriel. [locked] affiche le stade grisé (pas encore atteint).
 * Avec [grow], l'image grandit avec le stade ([PetGrowth.imageScale]), pieds posés en bas du cadre.
 */
@Composable
fun PetIllustration(
    pet: PetType,
    stage: PetStage,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
    grow: Boolean = true,
) {
    val image = PetImages.of(pet, stage)
    if (image != null) {
        Box(modifier.aspectRatio(1f), contentAlignment = Alignment.BottomCenter) {
            Image(
                painter = painterResource(image),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(if (grow) PetGrowth.imageScale(stage) else 1f),
                colorFilter = if (locked) LockedFilter else null,
                alpha = if (locked) 0.35f else 1f,
            )
        }
    } else {
        Canvas(
            modifier
                .aspectRatio(1f)
                .alpha(if (locked) 0.35f else 1f),
        ) { drawPet(pet, Look.of(stage)) }
    }
}

private val LockedFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

/**
 * Les 6 dessins vectoriels historiques, réutilisés pour les 15 stades tant qu'un animal
 * n'a pas ses images : bébé (mèche), 1 semaine (pousse), 1 mois (nœud), 3 mois (écharpe),
 * 6 mois (écharpe + fleur), 1 an (écharpe + couronne + étoiles).
 */
internal enum class Look(val fromMillis: Long) {
    BABY(0L),
    ONE_WEEK(PetStage.S04.thresholdMillis),
    ONE_MONTH(PetStage.S06.thresholdMillis),
    THREE_MONTHS(PetStage.S08.thresholdMillis),
    SIX_MONTHS(PetStage.S09.thresholdMillis),
    ONE_YEAR(PetStage.S11.thresholdMillis);

    companion object {
        fun of(stage: PetStage): Look = entries.last { stage.thresholdMillis >= it.fromMillis }
    }
}

private val STAGE_SCALE = floatArrayOf(0.6f, 0.68f, 0.76f, 0.84f, 0.92f, 1f)

private val Ink = Color(0xFF263238)
private val Blush = Color(0x66FF8A80)
private val Pink = Color(0xFFFFB6C1)
private val Gold = Color(0xFFFFC107)
private val LeafGreen = Color(0xFF66BB6A)
private val ScarfGreen = Color(0xFF2E7D32)
private val BowRed = Color(0xFFE53935)

/** Position de la tête (coordonnées normalisées 0..1) pour placer les accessoires. */
private data class Anchor(val x: Float, val y: Float, val r: Float, val neckY: Float)

private fun DrawScope.drawPet(pet: PetType, stage: Look) {
    val u = size.minDimension
    translate(left = (size.width - u) / 2f, top = (size.height - u) / 2f) {
        val pen = Pen(this, u)
        pen.oval(Color(0x1A000000), 0.5f, 0.93f, 0.5f, 0.06f)
        if (stage == Look.ONE_YEAR) pen.sparkles()
        scale(STAGE_SCALE[stage.ordinal], pivot = Offset(u * 0.5f, u * 0.93f)) {
            val p = Pen(this, u)
            val baby = stage == Look.BABY
            val anchor = when (pet) {
                PetType.CAT -> p.cat(baby)
                PetType.DOG -> p.dog(baby)
                PetType.PANDA -> p.panda(baby)
                PetType.FISH -> p.fish(baby)
                PetType.NEWT -> p.newt(baby)
                PetType.HEN -> p.hen(stage)
            }
            p.accessories(anchor, stage)
        }
    }
}

private class Pen(val s: DrawScope, val u: Float) {
    fun o(x: Float, y: Float) = Offset(x * u, y * u)

    fun circle(c: Color, x: Float, y: Float, r: Float) =
        s.drawCircle(color = c, radius = r * u, center = o(x, y))

    fun oval(c: Color, x: Float, y: Float, w: Float, h: Float) =
        s.drawOval(color = c, topLeft = o(x - w / 2, y - h / 2), size = Size(w * u, h * u))

    fun rect(c: Color, x: Float, y: Float, w: Float, h: Float, radius: Float = 0.02f) =
        s.drawRoundRect(
            color = c, topLeft = o(x, y), size = Size(w * u, h * u),
            cornerRadius = CornerRadius(radius * u, radius * u),
        )

    fun poly(c: Color, vararg p: Float) {
        val path = Path().apply {
            moveTo(p[0] * u, p[1] * u)
            var i = 2
            while (i < p.size) {
                lineTo(p[i] * u, p[i + 1] * u)
                i += 2
            }
            close()
        }
        s.drawPath(path = path, color = c)
    }

    fun line(c: Color, x1: Float, y1: Float, x2: Float, y2: Float, w: Float = 0.012f) =
        s.drawLine(color = c, start = o(x1, y1), end = o(x2, y2), strokeWidth = w * u, cap = StrokeCap.Round)

    fun curve(c: Color, w: Float, vararg p: Float) {
        val path = Path().apply {
            moveTo(p[0] * u, p[1] * u)
            cubicTo(p[2] * u, p[3] * u, p[4] * u, p[5] * u, p[6] * u, p[7] * u)
        }
        s.drawPath(path = path, color = c, style = Stroke(width = w * u, cap = StrokeCap.Round))
    }

    fun arc(c: Color, x: Float, y: Float, w: Float, h: Float, start: Float, sweep: Float, sw: Float = 0.012f) =
        s.drawArc(
            color = c, startAngle = start, sweepAngle = sweep, useCenter = false,
            topLeft = o(x - w / 2, y - h / 2), size = Size(w * u, h * u),
            style = Stroke(width = sw * u, cap = StrokeCap.Round),
        )

    fun eye(x: Float, y: Float, r: Float) {
        circle(Ink, x, y, r)
        circle(Color.White, x + r * 0.35f, y - r * 0.35f, r * 0.38f)
    }

    fun eyes(x: Float, y: Float, gap: Float, baby: Boolean) {
        val r = if (baby) 0.036f else 0.028f
        eye(x - gap / 2, y, r)
        eye(x + gap / 2, y, r)
    }

    fun blush(x: Float, y: Float, gap: Float) {
        oval(Blush, x - gap / 2, y, 0.06f, 0.035f)
        oval(Blush, x + gap / 2, y, 0.06f, 0.035f)
    }

    fun smile(x: Float, y: Float, w: Float) = arc(Ink, x, y - w / 4, w, w / 2, 20f, 140f, 0.01f)

    fun star(c: Color, x: Float, y: Float, r: Float) = poly(
        c,
        x, y - r, x + r * 0.3f, y - r * 0.3f, x + r, y, x + r * 0.3f, y + r * 0.3f,
        x, y + r, x - r * 0.3f, y + r * 0.3f, x - r, y, x - r * 0.3f, y - r * 0.3f,
    )

    fun sparkles() {
        star(Gold, 0.15f, 0.25f, 0.045f)
        star(Gold, 0.86f, 0.2f, 0.035f)
        star(Gold, 0.88f, 0.62f, 0.04f)
        star(Gold, 0.12f, 0.66f, 0.03f)
    }

    // --- Animaux -------------------------------------------------------------

    fun cat(baby: Boolean): Anchor {
        val fur = Color(0xFFF4A259)
        val dark = Color(0xFFD9822B)
        val light = Color(0xFFFFE0B2)
        curve(dark, 0.05f, 0.66f, 0.82f, 0.9f, 0.84f, 0.9f, 0.6f, 0.8f, 0.56f)
        oval(fur, 0.5f, 0.74f, 0.42f, 0.32f)
        oval(light, 0.5f, 0.77f, 0.24f, 0.2f)
        oval(light, 0.4f, 0.89f, 0.1f, 0.06f)
        oval(light, 0.6f, 0.89f, 0.1f, 0.06f)
        poly(fur, 0.3f, 0.36f, 0.33f, 0.15f, 0.46f, 0.27f)
        poly(fur, 0.7f, 0.36f, 0.67f, 0.15f, 0.54f, 0.27f)
        poly(Pink, 0.33f, 0.32f, 0.345f, 0.21f, 0.42f, 0.29f)
        poly(Pink, 0.67f, 0.32f, 0.655f, 0.21f, 0.58f, 0.29f)
        circle(fur, 0.5f, 0.42f, 0.21f)
        line(dark, 0.5f, 0.23f, 0.5f, 0.29f, 0.014f)
        line(dark, 0.45f, 0.24f, 0.46f, 0.29f, 0.012f)
        line(dark, 0.55f, 0.24f, 0.54f, 0.29f, 0.012f)
        oval(light, 0.5f, 0.5f, 0.16f, 0.1f)
        eyes(0.5f, 0.4f, 0.16f, baby)
        blush(0.5f, 0.47f, 0.25f)
        poly(Pink, 0.48f, 0.47f, 0.52f, 0.47f, 0.5f, 0.495f)
        smile(0.5f, 0.515f, 0.05f)
        line(Ink, 0.38f, 0.49f, 0.26f, 0.47f, 0.006f)
        line(Ink, 0.38f, 0.51f, 0.26f, 0.53f, 0.006f)
        line(Ink, 0.62f, 0.49f, 0.74f, 0.47f, 0.006f)
        line(Ink, 0.62f, 0.51f, 0.74f, 0.53f, 0.006f)
        return Anchor(0.5f, 0.42f, 0.21f, 0.6f)
    }

    fun dog(baby: Boolean): Anchor {
        val fur = Color(0xFFC68B59)
        val ear = Color(0xFF8D5A3B)
        val light = Color(0xFFF3E0C8)
        curve(fur, 0.05f, 0.68f, 0.78f, 0.82f, 0.74f, 0.86f, 0.62f, 0.8f, 0.55f)
        oval(fur, 0.5f, 0.74f, 0.42f, 0.32f)
        oval(light, 0.5f, 0.77f, 0.24f, 0.2f)
        oval(light, 0.4f, 0.89f, 0.1f, 0.06f)
        oval(light, 0.6f, 0.89f, 0.1f, 0.06f)
        circle(fur, 0.5f, 0.42f, 0.21f)
        oval(ear, 0.3f, 0.45f, 0.12f, 0.24f)
        oval(ear, 0.7f, 0.45f, 0.12f, 0.24f)
        oval(ear, 0.58f, 0.33f, 0.08f, 0.07f)
        oval(light, 0.5f, 0.5f, 0.18f, 0.12f)
        eyes(0.5f, 0.39f, 0.16f, baby)
        blush(0.5f, 0.47f, 0.26f)
        oval(Ink, 0.5f, 0.47f, 0.07f, 0.045f)
        smile(0.5f, 0.515f, 0.06f)
        oval(Color(0xFFE57373), 0.5f, 0.545f, 0.04f, 0.04f)
        return Anchor(0.5f, 0.42f, 0.21f, 0.6f)
    }

    fun panda(baby: Boolean): Anchor {
        val white = Color(0xFFFAFAFA)
        val black = Color(0xFF263238)
        oval(white, 0.5f, 0.74f, 0.44f, 0.34f)
        oval(black, 0.31f, 0.72f, 0.12f, 0.2f)
        oval(black, 0.69f, 0.72f, 0.12f, 0.2f)
        oval(black, 0.38f, 0.88f, 0.14f, 0.09f)
        oval(black, 0.62f, 0.88f, 0.14f, 0.09f)
        circle(black, 0.33f, 0.26f, 0.07f)
        circle(black, 0.67f, 0.26f, 0.07f)
        circle(white, 0.5f, 0.42f, 0.22f)
        oval(black, 0.42f, 0.41f, 0.09f, 0.11f)
        oval(black, 0.58f, 0.41f, 0.09f, 0.11f)
        val r = if (baby) 0.026f else 0.02f
        circle(Color.White, 0.425f, 0.4f, r)
        circle(Color.White, 0.575f, 0.4f, r)
        circle(black, 0.43f, 0.4f, r * 0.55f)
        circle(black, 0.58f, 0.4f, r * 0.55f)
        blush(0.5f, 0.49f, 0.28f)
        oval(black, 0.5f, 0.48f, 0.05f, 0.03f)
        smile(0.5f, 0.505f, 0.05f)
        return Anchor(0.5f, 0.42f, 0.22f, 0.61f)
    }

    fun fish(baby: Boolean): Anchor {
        val body = Color(0xFF4FC3F7)
        val fin = Color(0xFF0288D1)
        val belly = Color(0xFFB3E5FC)
        circle(Color(0x8881D4FA), 0.2f, 0.32f, 0.03f)
        circle(Color(0x8881D4FA), 0.14f, 0.22f, 0.02f)
        circle(Color(0x8881D4FA), 0.2f, 0.13f, 0.014f)
        poly(fin, 0.7f, 0.58f, 0.9f, 0.42f, 0.9f, 0.76f)
        poly(fin, 0.38f, 0.42f, 0.5f, 0.28f, 0.62f, 0.43f)
        poly(fin, 0.45f, 0.72f, 0.52f, 0.84f, 0.58f, 0.72f)
        oval(body, 0.48f, 0.58f, 0.5f, 0.36f)
        oval(belly, 0.46f, 0.65f, 0.3f, 0.14f)
        line(Color(0x5503A9F4), 0.56f, 0.43f, 0.56f, 0.73f, 0.025f)
        line(Color(0x5503A9F4), 0.64f, 0.46f, 0.64f, 0.7f, 0.022f)
        oval(fin, 0.5f, 0.62f, 0.1f, 0.06f)
        val r = if (baby) 0.04f else 0.032f
        circle(Color.White, 0.36f, 0.53f, r * 1.4f)
        eye(0.355f, 0.535f, r)
        oval(Blush, 0.37f, 0.61f, 0.06f, 0.035f)
        arc(Ink, 0.27f, 0.6f, 0.05f, 0.04f, 20f, 140f, 0.01f)
        return Anchor(0.42f, 0.58f, 0.18f, 0.68f)
    }

    fun newt(baby: Boolean): Anchor {
        val skin = Color(0xFFF8A5C2)
        val gill = Color(0xFFF06292)
        val belly = Color(0xFFFCE4EC)
        oval(skin, 0.74f, 0.8f, 0.32f, 0.1f)
        oval(skin, 0.5f, 0.76f, 0.4f, 0.24f)
        oval(belly, 0.5f, 0.8f, 0.26f, 0.12f)
        oval(gill, 0.36f, 0.88f, 0.08f, 0.06f)
        oval(gill, 0.62f, 0.88f, 0.08f, 0.06f)
        for ((ex, ey) in listOf(0.16f to 0.3f, 0.12f to 0.42f, 0.16f to 0.54f)) {
            line(gill, 0.3f, 0.43f, ex, ey, 0.03f)
            circle(gill, ex, ey, 0.025f)
            line(gill, 0.7f, 0.43f, 1f - ex, ey, 0.03f)
            circle(gill, 1f - ex, ey, 0.025f)
        }
        oval(skin, 0.5f, 0.45f, 0.46f, 0.34f)
        eyes(0.5f, 0.43f, 0.24f, baby)
        blush(0.5f, 0.5f, 0.32f)
        smile(0.5f, 0.505f, 0.12f)
        return Anchor(0.5f, 0.45f, 0.17f, 0.62f)
    }

    fun hen(stage: Look): Anchor {
        val chick = stage == Look.BABY || stage == Look.ONE_WEEK
        val body = if (chick) Color(0xFFFFE082) else Color(0xFFFFF8E1)
        val wing = if (chick) Color(0xFFFFD54F) else Color(0xFFEFE5CF)
        val beak = Color(0xFFFFA000)
        line(beak, 0.44f, 0.84f, 0.44f, 0.92f, 0.018f)
        line(beak, 0.56f, 0.84f, 0.56f, 0.92f, 0.018f)
        if (!chick) {
            poly(Color(0xFF8D6E63), 0.66f, 0.64f, 0.86f, 0.44f, 0.82f, 0.72f)
            poly(Color(0xFFA1887F), 0.66f, 0.66f, 0.8f, 0.52f, 0.78f, 0.74f)
        }
        oval(body, 0.5f, 0.68f, 0.44f, 0.36f)
        oval(wing, 0.6f, 0.7f, 0.18f, 0.14f)
        oval(wing, 0.4f, 0.7f, 0.18f, 0.14f)
        circle(body, 0.5f, 0.4f, 0.17f)
        if (!chick) {
            circle(BowRed, 0.45f, 0.245f, 0.035f)
            circle(BowRed, 0.5f, 0.225f, 0.04f)
            circle(BowRed, 0.55f, 0.245f, 0.035f)
            oval(BowRed, 0.5f, 0.52f, 0.04f, 0.06f)
        }
        eyes(0.5f, 0.37f, 0.13f, stage == Look.BABY)
        blush(0.5f, 0.44f, 0.2f)
        poly(beak, 0.46f, 0.43f, 0.54f, 0.43f, 0.5f, 0.49f)
        return Anchor(0.5f, 0.4f, 0.17f, 0.56f)
    }

    // --- Accessoires par stade ------------------------------------------------

    fun accessories(a: Anchor, stage: Look) {
        val top = a.y - a.r
        if (stage.ordinal >= Look.THREE_MONTHS.ordinal) {
            rect(ScarfGreen, a.x - a.r * 0.85f, a.neckY - 0.03f, a.r * 1.7f, 0.06f, 0.03f)
            rect(ScarfGreen, a.x + a.r * 0.35f, a.neckY - 0.01f, 0.05f, 0.12f, 0.015f)
            line(Color(0xFFA5D6A7), a.x - a.r * 0.6f, a.neckY, a.x + a.r * 0.6f, a.neckY, 0.008f)
        }
        when (stage) {
            Look.BABY ->
                arc(Ink, a.x + 0.015f, top - 0.025f, 0.05f, 0.05f, 90f, 270f, 0.012f)

            Look.ONE_WEEK -> {
                line(LeafGreen, a.x, top + 0.01f, a.x, top - 0.07f, 0.014f)
                oval(LeafGreen, a.x - 0.035f, top - 0.07f, 0.07f, 0.035f)
                oval(Color(0xFF81C784), a.x + 0.035f, top - 0.085f, 0.07f, 0.035f)
            }

            Look.ONE_MONTH -> bow(a.x + a.r * 0.6f, a.y - a.r * 0.8f)

            Look.SIX_MONTHS -> flower(a.x + a.r * 0.55f, a.y - a.r * 0.85f)

            Look.ONE_YEAR -> {
                val x = a.x
                val y = top
                poly(
                    Gold,
                    x - 0.09f, y + 0.02f, x - 0.09f, y - 0.06f, x - 0.045f, y - 0.02f,
                    x, y - 0.08f, x + 0.045f, y - 0.02f, x + 0.09f, y - 0.06f, x + 0.09f, y + 0.02f,
                )
                circle(BowRed, x, y - 0.005f, 0.014f)
                circle(Color(0xFF42A5F5), x - 0.055f, y + 0.0f, 0.01f)
                circle(Color(0xFF42A5F5), x + 0.055f, y + 0.0f, 0.01f)
            }

            Look.THREE_MONTHS -> Unit
        }
    }

    private fun bow(x: Float, y: Float) {
        poly(BowRed, x, y, x - 0.06f, y - 0.035f, x - 0.06f, y + 0.035f)
        poly(BowRed, x, y, x + 0.06f, y - 0.035f, x + 0.06f, y + 0.035f)
        circle(Color(0xFFB71C1C), x, y, 0.015f)
    }

    private fun flower(x: Float, y: Float) {
        val petal = Color(0xFFF48FB1)
        circle(petal, x, y - 0.025f, 0.02f)
        circle(petal, x, y + 0.025f, 0.02f)
        circle(petal, x - 0.025f, y, 0.02f)
        circle(petal, x + 0.025f, y, 0.02f)
        circle(Gold, x, y, 0.016f)
    }
}
