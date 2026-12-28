package com.scrollsitter.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.scrollsitter.app.R
import com.scrollsitter.app.data.Mood

private val Fabric = Color(0xFFF4B93A)
private val FabricLight = Color(0xFFFFD270)
private val FabricDark = Color(0xFFD99620)
private val Ink = Color(0xFF1B2745)
private val Wood = Color(0xFF7A4B2E)
private val Blanket = Color(0xFF3E6BDB)
private val BlanketStripe = Color(0xFFBFD0FA)
private val Blush = Color(0xFFEF8B5A)

@get:StringRes
private val Mood.description
    get() = when (this) {
        Mood.COSY -> R.string.nook_cosy
        Mood.CURIOUS -> R.string.nook_curious
        Mood.DROWSY -> R.string.nook_drowsy
        Mood.ASLEEP -> R.string.nook_asleep
    }

/** Nook the armchair. Drawn on a 200 x 200 grid. */
@Composable
fun Nook(mood: Mood, modifier: Modifier = Modifier) {
    val description = stringResource(mood.description)
    Canvas(modifier.aspectRatio(1f).semantics { contentDescription = description }) {
        scale(size.width / 200f, pivot = Offset.Zero) {
            chair()
            face(mood)
            if (mood == Mood.ASLEEP) blanket()
            arms()
        }
    }
}

private fun DrawScope.block(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r))

private fun DrawScope.line(vararg points: Pair<Float, Float>, width: Float = 4.5f, color: Color = Ink) {
    val path = Path().apply {
        moveTo(points[0].first, points[0].second)
        if (points.size == 3) quadraticTo(points[1].first, points[1].second, points[2].first, points[2].second)
        else points.drop(1).forEach { lineTo(it.first, it.second) }
    }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.chair() {
    block(Wood, 48f, 172f, 12f, 24f, 5f)
    block(Wood, 140f, 172f, 12f, 24f, 5f)
    block(Fabric, 38f, 14f, 124f, 150f, 50f)
    block(FabricDark, 30f, 136f, 140f, 44f, 16f)
    block(FabricLight, 44f, 122f, 112f, 32f, 14f)
}

private fun DrawScope.arms() {
    for (x in listOf(14f, 150f)) {
        block(FabricDark, x, 98f, 36f, 82f, 18f)
        block(Fabric, x, 94f, 36f, 74f, 18f)
    }
}

private fun DrawScope.face(mood: Mood) {
    val left = 78f
    val right = 122f
    val y = 70f
    when (mood) {
        Mood.COSY -> {
            for (x in listOf(left, right)) line(x - 8 to y + 3, x to y - 9, x + 8 to y + 3)
            line(88f to 86f, 100f to 100f, 112f to 86f)
        }
        Mood.CURIOUS -> {
            for (x in listOf(left, right)) {
                drawCircle(Color.White, 11f, Offset(x, y))
                drawCircle(Ink, 6f, Offset(x + 4, y - 2))
            }
            line(right - 9 to y - 19, right to y - 26, right + 10 to y - 20)
            drawCircle(Ink, 4.5f, Offset(100f, 93f))
        }
        Mood.DROWSY -> {
            // Lids droop at the outer corners: level or inward-sloping lids read as annoyed.
            for ((x, outer) in listOf(left to -1f, right to 1f)) {
                drawArc(Color.White, 0f, 180f, true, Offset(x - 11, y - 9), Size(22f, 22f))
                drawArc(Ink, 0f, 180f, true, Offset(x - 6, y - 4), Size(12f, 12f))
                line(x - outer * 11 to y - 1, x to y - 1, x + outer * 13 to y + 7)
                line(x - outer * 7 to y - 21, x + outer * 9 to y - 16, width = 3.5f)
            }
            drawOval(Ink, Offset(93f, 88f), Size(14f, 18f))
            drawOval(Blush, Offset(96f, 97f), Size(8f, 7f))
        }
        Mood.ASLEEP -> {
            for (x in listOf(left, right)) line(x - 9 to y, x to y + 10, x + 9 to y)
            drawOval(Ink, Offset(95f, 88f), Size(10f, 8f))
            line(166f to 34f, 180f to 34f, 166f to 50f, 180f to 50f, color = Blanket)
            line(184f to 10f, 194f to 10f, 184f to 22f, 194f to 22f, width = 3.5f, color = Blanket)
        }
    }
    for (x in listOf(62f, 138f)) drawCircle(Blush.copy(alpha = 0.55f), 7f, Offset(x, 86f))
}

private fun DrawScope.blanket() {
    block(Blanket, 40f, 112f, 120f, 62f, 12f)
    for (y in listOf(126f, 142f, 158f)) block(BlanketStripe, 40f, y, 120f, 4f, 0f)
}
