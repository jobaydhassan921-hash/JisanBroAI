package com.jisanbro.ai.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jisanbro.ai.ui.theme.JisanColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated assistant. If you add res/drawable/hero.png (transparent PNG), it is used and
 * animated (float + breathe). Otherwise an original drawn companion is shown.
 */
@Composable
fun AssistantHero() {
    val ctx = LocalContext.current
    val resId = remember { ctx.resources.getIdentifier("hero", "drawable", ctx.packageName) }
    val t = rememberInfiniteTransition(label = "hero")
    val bob by t.animateFloat(-8f, 8f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val breathe by t.animateFloat(0.98f, 1.03f, infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "br")
    val glow by t.animateFloat(0.35f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "gl")
    val blink by t.animateFloat(1f, 1f, infiniteRepeatable(keyframes {
        durationMillis = 4200; 1f at 0; 1f at 3900; 0.08f at 4000; 1f at 4100
    }), label = "blink")
    val wave by t.animateFloat(-25f, 25f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "wave")

    Box(Modifier.size(width = 300.dp, height = 380.dp)) {
        Canvas(Modifier.fillMaxSize()) {   // floor rings
            val cx = size.width / 2; val cy = size.height * 0.92f
            for (i in 0..2) {
                val w = size.width * (0.55f + i * 0.2f)
                drawOval(JisanColors.Cyan.copy(alpha = glow * (0.7f - i * 0.2f)),
                    Offset(cx - w / 2, cy - w * 0.12f), Size(w, w * 0.24f), style = Stroke(3.dp.toPx()))
            }
        }
        if (resId != 0) {
            Image(painterResource(resId), null, Modifier.fillMaxSize().graphicsLayer {
                translationY = bob.dp.toPx(); scaleX = breathe; scaleY = breathe
                transformOrigin = TransformOrigin(0.5f, 1f)
            })
        } else {
            Canvas(Modifier.fillMaxSize()) { drawCompanion(bob.dp.toPx(), breathe, glow, blink, wave) }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCompanion(
    bob: Float, breathe: Float, glow: Float, blink: Float, wave: Float,
) {
    val w = size.width; val h = size.height; val cx = w / 2
    translate(top = bob) {
        // arms (right arm waves)
        val shoulderY = h * 0.60f
        drawLine(JisanColors.Blue, Offset(cx - w * 0.17f, shoulderY), Offset(cx - w * 0.27f, h * 0.74f), 14.dp.toPx(), StrokeCap.Round)
        val a = Math.toRadians((-60.0 + wave))
        val hand = Offset(cx + w * 0.17f + (w * 0.2f * cos(a)).toFloat(), shoulderY + (w * 0.2f * sin(a)).toFloat())
        drawLine(JisanColors.Blue, Offset(cx + w * 0.17f, shoulderY), hand, 14.dp.toPx(), StrokeCap.Round)
        drawCircle(JisanColors.Cyan, 9.dp.toPx(), hand)
        // body
        drawRoundRect(Brush.verticalGradient(listOf(JisanColors.Cyan, JisanColors.Blue, JisanColors.Purple), h * 0.55f, h * 0.82f),
            Offset(cx - w * 0.19f, h * 0.55f), Size(w * 0.38f * breathe, h * 0.27f * breathe), CornerRadius(36.dp.toPx()))
        drawCircle(Color.White.copy(alpha = glow), 8.dp.toPx(), Offset(cx, h * 0.67f))   // core light
        // headphones / side pods
        val headY = h * 0.34f; val r = w * 0.21f
        drawCircle(JisanColors.Purple, 18.dp.toPx(), Offset(cx - r - 4.dp.toPx(), headY))
        drawCircle(JisanColors.Purple, 18.dp.toPx(), Offset(cx + r + 4.dp.toPx(), headY))
        // antenna
        drawLine(Color(0xFF9FB3D9), Offset(cx, headY - r), Offset(cx, headY - r - 28.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
        drawCircle(JisanColors.Cyan.copy(alpha = glow), 8.dp.toPx(), Offset(cx, headY - r - 30.dp.toPx()))
        // head
        drawCircle(Brush.radialGradient(listOf(Color(0xFFEAF2FF), Color(0xFF9FB8E8)), Offset(cx, headY), r), r, Offset(cx, headY))
        // visor + eyes (blink)
        drawRoundRect(Color(0xFF07122E), Offset(cx - r * 0.78f, headY - r * 0.38f), Size(r * 1.56f, r * 0.8f), CornerRadius(22.dp.toPx()))
        val eyeH = r * 0.34f * blink
        listOf(-0.36f, 0.36f).forEach { dx ->
            drawOval(JisanColors.Cyan, Offset(cx + r * dx - r * 0.12f, headY - eyeH / 2 - r * 0.02f), Size(r * 0.24f, eyeH))
        }
        drawArc(JisanColors.Cyan, 20f, 140f, false, Offset(cx - r * 0.18f, headY + r * 0.02f), Size(r * 0.36f, r * 0.24f),
            style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
    }
}
