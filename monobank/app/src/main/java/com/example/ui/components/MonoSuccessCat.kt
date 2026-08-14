package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MonoSuccessCat(
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cat_dance")
    val pawOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "paw_anim"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            val bodyColor = Color(0xFFF3F4F6)
            val outlineColor = Color(0xFF374151)
            val pinkEar = Color(0xFFFF8A80)
            val coinGold = Color(0xFFFFC107)

            // Body
            drawOval(
                color = bodyColor,
                topLeft = Offset(w * 0.18f, h * 0.28f),
                size = Size(w * 0.64f, h * 0.64f)
            )
            drawOval(
                color = outlineColor,
                topLeft = Offset(w * 0.18f, h * 0.28f),
                size = Size(w * 0.64f, h * 0.64f),
                style = Stroke(width = w * 0.03f)
            )

            // Left Ear
            val leftEar = Path().apply {
                moveTo(w * 0.26f, h * 0.35f)
                lineTo(w * 0.20f, h * 0.12f)
                lineTo(w * 0.44f, h * 0.24f)
                close()
            }
            drawPath(leftEar, bodyColor, style = Fill)
            drawPath(leftEar, outlineColor, style = Stroke(width = w * 0.03f))

            val leftPink = Path().apply {
                moveTo(w * 0.28f, h * 0.32f)
                lineTo(w * 0.24f, h * 0.16f)
                lineTo(w * 0.40f, h * 0.24f)
                close()
            }
            drawPath(leftPink, pinkEar, style = Fill)

            // Right Ear
            val rightEar = Path().apply {
                moveTo(w * 0.74f, h * 0.35f)
                lineTo(w * 0.80f, h * 0.12f)
                lineTo(w * 0.56f, h * 0.24f)
                close()
            }
            drawPath(rightEar, bodyColor, style = Fill)
            drawPath(rightEar, outlineColor, style = Stroke(width = w * 0.03f))

            val rightPink = Path().apply {
                moveTo(w * 0.72f, h * 0.32f)
                lineTo(w * 0.76f, h * 0.16f)
                lineTo(w * 0.60f, h * 0.24f)
                close()
            }
            drawPath(rightPink, pinkEar, style = Fill)

            // Happy Eyes ^ ^
            val leftEye = Path().apply {
                moveTo(w * 0.32f, h * 0.46f)
                quadraticTo(w * 0.39f, h * 0.40f, w * 0.46f, h * 0.46f)
            }
            drawPath(leftEye, outlineColor, style = Stroke(width = w * 0.04f))

            val rightEye = Path().apply {
                moveTo(w * 0.54f, h * 0.46f)
                quadraticTo(w * 0.61f, h * 0.40f, w * 0.68f, h * 0.46f)
            }
            drawPath(rightEye, outlineColor, style = Stroke(width = w * 0.04f))

            // Cheeks
            drawCircle(Color(0x66FF8A80), radius = w * 0.07f, center = Offset(w * 0.28f, h * 0.54f))
            drawCircle(Color(0x66FF8A80), radius = w * 0.07f, center = Offset(w * 0.72f, h * 0.54f))

            // Nose
            val nose = Path().apply {
                moveTo(w * 0.47f, h * 0.52f)
                lineTo(w * 0.53f, h * 0.52f)
                lineTo(w * 0.50f, h * 0.56f)
                close()
            }
            drawPath(nose, Color(0xFFFF5252), style = Fill)

            // Happy Mouth :3
            val mouth = Path().apply {
                moveTo(w * 0.50f, h * 0.56f)
                lineTo(w * 0.50f, h * 0.60f)
                moveTo(w * 0.40f, h * 0.61f)
                quadraticTo(w * 0.45f, h * 0.66f, w * 0.50f, h * 0.60f)
                quadraticTo(w * 0.55f, h * 0.66f, w * 0.60f, h * 0.61f)
            }
            drawPath(mouth, outlineColor, style = Stroke(width = w * 0.035f))

            // Left Whiskers
            drawLine(outlineColor, Offset(w * 0.16f, h * 0.52f), Offset(w * 0.30f, h * 0.55f), w * 0.025f)
            drawLine(outlineColor, Offset(w * 0.14f, h * 0.60f), Offset(w * 0.28f, h * 0.60f), w * 0.025f)

            // Right Whiskers
            drawLine(outlineColor, Offset(w * 0.84f, h * 0.52f), Offset(w * 0.70f, h * 0.55f), w * 0.025f)
            drawLine(outlineColor, Offset(w * 0.86f, h * 0.60f), Offset(w * 0.72f, h * 0.60f), w * 0.025f)

            // Paws waving up with animated offset
            // Left Paw
            drawCircle(bodyColor, radius = w * 0.09f, center = Offset(w * 0.24f, h * 0.72f + pawOffset))
            drawCircle(outlineColor, radius = w * 0.09f, center = Offset(w * 0.24f, h * 0.72f + pawOffset), style = Stroke(w * 0.03f))

            // Right Paw
            drawCircle(bodyColor, radius = w * 0.09f, center = Offset(w * 0.76f, h * 0.72f - pawOffset))
            drawCircle(outlineColor, radius = w * 0.09f, center = Offset(w * 0.76f, h * 0.72f - pawOffset), style = Stroke(w * 0.03f))

            // Monobank Gold Coin in paws
            drawCircle(coinGold, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.76f))
            drawCircle(Color(0xFFFFA000), radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.76f), style = Stroke(w * 0.025f))

            // Hryvnia symbol ₴ on coin
            drawLine(Color(0xFFE65100), Offset(w * 0.46f, h * 0.72f), Offset(w * 0.54f, h * 0.72f), w * 0.025f)
            drawLine(Color(0xFFE65100), Offset(w * 0.44f, h * 0.76f), Offset(w * 0.56f, h * 0.76f), w * 0.025f)
            drawLine(Color(0xFFE65100), Offset(w * 0.44f, h * 0.80f), Offset(w * 0.56f, h * 0.80f), w * 0.025f)
        }
    }
}
