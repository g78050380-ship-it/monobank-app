package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MonoGrumpySuccessCat(
    modifier: Modifier = Modifier,
    size: Dp = 150.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cat_tail")
    val tailWag by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tail_wag"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF3B82F6)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            val catWhite = Color(0xFFFFFFFF)
            val lineDark = Color(0xFF1E2430)
            val earPink = Color(0xFFFF8A80)
            val coinGold = Color(0xFFFFD54F)
            val coinStroke = Color(0xFFFFA000)
            val strokeW = w * 0.024f

            // 1. Tail in background (arched up on the left)
            val tailPath = Path().apply {
                moveTo(w * 0.40f, h * 0.65f)
                cubicTo(
                    w * 0.22f + tailWag, h * 0.55f,
                    w * 0.20f + tailWag, h * 0.22f,
                    w * 0.32f + tailWag, h * 0.14f
                )
                cubicTo(
                    w * 0.36f + tailWag, h * 0.12f,
                    w * 0.38f + tailWag, h * 0.18f,
                    w * 0.34f + tailWag, h * 0.25f
                )
                cubicTo(
                    w * 0.28f + tailWag, h * 0.38f,
                    w * 0.30f + tailWag, h * 0.55f,
                    w * 0.45f, h * 0.68f
                )
                close()
            }
            drawPath(tailPath, catWhite, style = Fill)
            drawPath(tailPath, lineDark, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 2. Back legs / Hips
            // Back Left Leg
            val backLeftLeg = Path().apply {
                moveTo(w * 0.32f, h * 0.62f)
                lineTo(w * 0.34f, h * 0.78f)
                lineTo(w * 0.42f, h * 0.78f)
                lineTo(w * 0.40f, h * 0.62f)
                close()
            }
            drawPath(backLeftLeg, catWhite, style = Fill)
            drawPath(backLeftLeg, lineDark, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 3. Cat Body
            val bodyPath = Path().apply {
                moveTo(w * 0.42f, h * 0.48f)
                cubicTo(w * 0.30f, h * 0.52f, w * 0.32f, h * 0.70f, w * 0.38f, h * 0.75f)
                lineTo(w * 0.65f, h * 0.75f)
                cubicTo(w * 0.68f, h * 0.65f, w * 0.66f, h * 0.52f, w * 0.58f, h * 0.48f)
                close()
            }
            drawPath(bodyPath, catWhite, style = Fill)
            drawPath(bodyPath, lineDark, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 4. Front Legs
            // Front Left Leg
            val frontLeftLeg = Path().apply {
                moveTo(w * 0.45f, h * 0.60f)
                lineTo(w * 0.45f, h * 0.80f)
                lineTo(w * 0.52f, h * 0.80f)
                lineTo(w * 0.52f, h * 0.60f)
                close()
            }
            drawPath(frontLeftLeg, catWhite, style = Fill)
            drawPath(frontLeftLeg, lineDark, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Front Right Leg
            val frontRightLeg = Path().apply {
                moveTo(w * 0.54f, h * 0.60f)
                lineTo(w * 0.54f, h * 0.76f)
                lineTo(w * 0.61f, h * 0.76f)
                lineTo(w * 0.61f, h * 0.60f)
                close()
            }
            drawPath(frontRightLeg, catWhite, style = Fill)
            drawPath(frontRightLeg, lineDark, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // 5. Gold Coin under paws
            drawRoundRect(
                color = coinGold,
                topLeft = Offset(w * 0.52f, h * 0.76f),
                size = Size(w * 0.16f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f, h * 0.03f)
            )
            drawRoundRect(
                color = coinStroke,
                topLeft = Offset(w * 0.52f, h * 0.76f),
                size = Size(w * 0.16f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f, h * 0.03f),
                style = Stroke(strokeW * 0.8f)
            )
            // Coin ribs
            drawLine(coinStroke, Offset(w * 0.56f, h * 0.77f), Offset(w * 0.56f, h * 0.81f), strokeW * 0.6f)
            drawLine(coinStroke, Offset(w * 0.60f, h * 0.77f), Offset(w * 0.60f, h * 0.81f), strokeW * 0.6f)
            drawLine(coinStroke, Offset(w * 0.64f, h * 0.77f), Offset(w * 0.64f, h * 0.81f), strokeW * 0.6f)

            // 6. Cat Head
            val headPath = Path().apply {
                // Top between ears
                moveTo(w * 0.44f, h * 0.28f)
                lineTo(w * 0.58f, h * 0.28f)
                // Right ear
                lineTo(w * 0.66f, h * 0.15f)
                lineTo(w * 0.69f, h * 0.32f)
                // Right cheek
                cubicTo(w * 0.74f, h * 0.38f, w * 0.72f, h * 0.48f, w * 0.62f, h * 0.52f)
                // Chin / Collar
                lineTo(w * 0.40f, h * 0.52f)
                // Left cheek
                cubicTo(w * 0.32f, h * 0.48f, w * 0.30f, h * 0.38f, w * 0.35f, h * 0.32f)
                // Left ear
                lineTo(w * 0.38f, h * 0.15f)
                lineTo(w * 0.44f, h * 0.28f)
                close()
            }
            drawPath(headPath, catWhite, style = Fill)
            drawPath(headPath, lineDark, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Ear inners
            val leftEarInner = Path().apply {
                moveTo(w * 0.41f, h * 0.26f)
                lineTo(w * 0.38f, h * 0.18f)
                lineTo(w * 0.36f, h * 0.29f)
                close()
            }
            drawPath(leftEarInner, earPink, style = Fill)

            val rightEarInner = Path().apply {
                moveTo(w * 0.61f, h * 0.26f)
                lineTo(w * 0.65f, h * 0.18f)
                lineTo(w * 0.66f, h * 0.29f)
                close()
            }
            drawPath(rightEarInner, earPink, style = Fill)

            // Grumpy / Focused Eyebrows
            drawLine(lineDark, Offset(w * 0.40f, h * 0.31f), Offset(w * 0.47f, h * 0.35f), strokeW * 1.1f, StrokeCap.Round)
            drawLine(lineDark, Offset(w * 0.62f, h * 0.31f), Offset(w * 0.55f, h * 0.35f), strokeW * 1.1f, StrokeCap.Round)

            // Cat Eyes (Round with black pupils looking slightly down/grumpy)
            drawCircle(lineDark, radius = w * 0.038f, center = Offset(w * 0.44f, h * 0.38f))
            drawCircle(catWhite, radius = w * 0.015f, center = Offset(w * 0.43f, h * 0.37f))

            drawCircle(lineDark, radius = w * 0.038f, center = Offset(w * 0.58f, h * 0.38f))
            drawCircle(catWhite, radius = w * 0.015f, center = Offset(w * 0.57f, h * 0.37f))

            // Cat Nose (small inverted triangle)
            val nosePath = Path().apply {
                moveTo(w * 0.495f, h * 0.42f)
                lineTo(w * 0.525f, h * 0.42f)
                lineTo(w * 0.510f, h * 0.44f)
                close()
            }
            drawPath(nosePath, lineDark, style = Fill)

            // Cat Mouth
            val mouthPath = Path().apply {
                moveTo(w * 0.510f, h * 0.44f)
                lineTo(w * 0.510f, h * 0.465f)
                moveTo(w * 0.470f, h * 0.460f)
                cubicTo(w * 0.490f, h * 0.475f, w * 0.505f, h * 0.475f, w * 0.510f, h * 0.465f)
                cubicTo(w * 0.515f, h * 0.475f, w * 0.530f, h * 0.475f, w * 0.550f, h * 0.460f)
            }
            drawPath(mouthPath, lineDark, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round))

            // 7. QR Code Badge on Collar
            val badgeX = w * 0.465f
            val badgeY = h * 0.510f
            val badgeSize = w * 0.10f
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(badgeX, badgeY),
                size = Size(badgeSize, badgeSize),
                cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
            )
            drawRoundRect(
                color = lineDark,
                topLeft = Offset(badgeX, badgeY),
                size = Size(badgeSize, badgeSize),
                cornerRadius = CornerRadius(w * 0.015f, w * 0.015f),
                style = Stroke(strokeW * 0.7f)
            )
            // Mini QR squares
            drawRect(lineDark, topLeft = Offset(badgeX + badgeSize * 0.15f, badgeY + badgeSize * 0.15f), size = Size(badgeSize * 0.3f, badgeSize * 0.3f))
            drawRect(lineDark, topLeft = Offset(badgeX + badgeSize * 0.55f, badgeY + badgeSize * 0.15f), size = Size(badgeSize * 0.3f, badgeSize * 0.3f))
            drawRect(lineDark, topLeft = Offset(badgeX + badgeSize * 0.15f, badgeY + badgeSize * 0.55f), size = Size(badgeSize * 0.3f, badgeSize * 0.3f))
            drawRect(lineDark, topLeft = Offset(badgeX + badgeSize * 0.60f, badgeY + badgeSize * 0.60f), size = Size(badgeSize * 0.2f, badgeSize * 0.2f))
        }
    }
}
