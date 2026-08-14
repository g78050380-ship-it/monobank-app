package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MonoCatAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    hasNotification: Boolean = false
) {
    Box(
        modifier = modifier
            .size(size)
            .background(Color(0xFF2C3248), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        MonoCatFace(size = size * 0.75f)
        if (hasNotification) {
            Box(
                modifier = Modifier
                    .size(size * 0.28f)
                    .align(Alignment.TopEnd)
                    .background(Color(0xFFE53935), CircleShape)
            )
        }
    }
}

@Composable
fun MonoCatFace(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    isHappy: Boolean = true
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val catBodyColor = Color(0xFFF3F4F6)
        val catStripeColor = Color(0xFF9E9E9E)
        val catEarPink = Color(0xFFFF8A80)
        val catEyeColor = Color(0xFF212121)
        val catNoseColor = Color(0xFFFF5252)

        // Left ear
        val leftEar = Path().apply {
            moveTo(w * 0.18f, h * 0.38f)
            lineTo(w * 0.12f, h * 0.08f)
            lineTo(w * 0.42f, h * 0.22f)
            close()
        }
        drawPath(leftEar, catBodyColor, style = Fill)
        drawPath(leftEar, Color(0xFFBDBDBD), style = Stroke(width = w * 0.03f))

        // Inner Left Ear Pink
        val leftInnerEar = Path().apply {
            moveTo(w * 0.20f, h * 0.34f)
            lineTo(w * 0.16f, h * 0.14f)
            lineTo(w * 0.38f, h * 0.24f)
            close()
        }
        drawPath(leftInnerEar, catEarPink, style = Fill)

        // Right ear
        val rightEar = Path().apply {
            moveTo(w * 0.82f, h * 0.38f)
            lineTo(w * 0.88f, h * 0.08f)
            lineTo(w * 0.58f, h * 0.22f)
            close()
        }
        drawPath(rightEar, catBodyColor, style = Fill)
        drawPath(rightEar, Color(0xFFBDBDBD), style = Stroke(width = w * 0.03f))

        // Inner Right Ear Pink
        val rightInnerEar = Path().apply {
            moveTo(w * 0.80f, h * 0.34f)
            lineTo(w * 0.84f, h * 0.14f)
            lineTo(w * 0.62f, h * 0.24f)
            close()
        }
        drawPath(rightInnerEar, catEarPink, style = Fill)

        // Face Circle / Oval
        drawOval(
            color = catBodyColor,
            topLeft = Offset(w * 0.10f, h * 0.20f),
            size = Size(w * 0.80f, h * 0.72f)
        )

        // Cat forehead stripes
        drawLine(
            color = catStripeColor,
            start = Offset(w * 0.50f, h * 0.22f),
            end = Offset(w * 0.50f, h * 0.36f),
            strokeWidth = w * 0.04f
        )
        drawLine(
            color = catStripeColor,
            start = Offset(w * 0.38f, h * 0.25f),
            end = Offset(w * 0.42f, h * 0.35f),
            strokeWidth = w * 0.03f
        )
        drawLine(
            color = catStripeColor,
            start = Offset(w * 0.62f, h * 0.25f),
            end = Offset(w * 0.58f, h * 0.35f),
            strokeWidth = w * 0.03f
        )

        // Eyes
        if (isHappy) {
            // Happy closed eyes arcs "^ ^"
            val leftEye = Path().apply {
                moveTo(w * 0.28f, h * 0.52f)
                quadraticTo(w * 0.36f, h * 0.44f, w * 0.44f, h * 0.52f)
            }
            drawPath(leftEye, catEyeColor, style = Stroke(width = w * 0.05f))

            val rightEye = Path().apply {
                moveTo(w * 0.56f, h * 0.52f)
                quadraticTo(w * 0.64f, h * 0.44f, w * 0.72f, h * 0.52f)
            }
            drawPath(rightEye, catEyeColor, style = Stroke(width = w * 0.05f))
        } else {
            // Big open eyes
            drawCircle(catEyeColor, radius = w * 0.07f, center = Offset(w * 0.36f, h * 0.50f))
            drawCircle(catEyeColor, radius = w * 0.07f, center = Offset(w * 0.64f, h * 0.50f))
            drawCircle(Color.White, radius = w * 0.025f, center = Offset(w * 0.34f, h * 0.48f))
            drawCircle(Color.White, radius = w * 0.025f, center = Offset(w * 0.62f, h * 0.48f))
        }

        // Nose
        val nosePath = Path().apply {
            moveTo(w * 0.46f, h * 0.60f)
            lineTo(w * 0.54f, h * 0.60f)
            lineTo(w * 0.50f, h * 0.65f)
            close()
        }
        drawPath(nosePath, catNoseColor, style = Fill)

        // Mouth ":3"
        val mouthPath = Path().apply {
            moveTo(w * 0.50f, h * 0.65f)
            lineTo(w * 0.50f, h * 0.70f)
            moveTo(w * 0.38f, h * 0.71f)
            quadraticTo(w * 0.44f, h * 0.77f, w * 0.50f, h * 0.70f)
            quadraticTo(w * 0.56f, h * 0.77f, w * 0.62f, h * 0.71f)
        }
        drawPath(mouthPath, catEyeColor, style = Stroke(width = w * 0.035f))

        // Whiskers Left
        drawLine(catEyeColor, Offset(w * 0.12f, h * 0.58f), Offset(w * 0.28f, h * 0.62f), w * 0.025f)
        drawLine(catEyeColor, Offset(w * 0.10f, h * 0.68f), Offset(w * 0.26f, h * 0.68f), w * 0.025f)

        // Whiskers Right
        drawLine(catEyeColor, Offset(w * 0.88f, h * 0.58f), Offset(w * 0.72f, h * 0.62f), w * 0.025f)
        drawLine(catEyeColor, Offset(w * 0.90f, h * 0.68f), Offset(w * 0.74f, h * 0.68f), w * 0.025f)

        // Cheeks Blush
        drawCircle(Color(0x55FF8A80), radius = w * 0.08f, center = Offset(w * 0.24f, h * 0.64f))
        drawCircle(Color(0x55FF8A80), radius = w * 0.08f, center = Offset(w * 0.76f, h * 0.64f))
    }
}
