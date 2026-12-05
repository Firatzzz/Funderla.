package com.funderla.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun AvatarIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(64.dp)) {
        val w = size.width
        val h = size.height

        // Background lavender circle
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE7DAFF), Color(0xFFCBB1FA))
            )
        )

        // Shoulders / shirt
        drawOval(
            color = Color(0xFF6A3BB8),
            topLeft = Offset(w * 0.16f, h * 0.68f),
            size = Size(w * 0.68f, h * 0.45f)
        )

        // Neck
        drawRoundRect(
            color = Color(0xFFF3C6A5),
            topLeft = Offset(w * 0.42f, h * 0.57f),
            size = Size(w * 0.16f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.06f)
        )

        // Face
        drawCircle(
            color = Color(0xFFF8D5B8),
            radius = w * 0.22f,
            center = Offset(w * 0.50f, h * 0.42f)
        )

        // Hair
        val hairPath = Path().apply {
            moveTo(w * 0.28f, h * 0.39f)
            cubicTo(w * 0.27f, h * 0.17f, w * 0.72f, h * 0.15f, w * 0.73f, h * 0.38f)
            cubicTo(w * 0.67f, h * 0.28f, w * 0.42f, h * 0.26f, w * 0.28f, h * 0.39f)
            close()
        }
        drawPath(hairPath, color = Color(0xFF2B1D42))

        // Eyes
        drawCircle(color = Color(0xFF2B1D42), radius = w * 0.025f, center = Offset(w * 0.42f, h * 0.43f))
        drawCircle(color = Color(0xFF2B1D42), radius = w * 0.025f, center = Offset(w * 0.58f, h * 0.43f))

        // Smile
        drawArc(
            color = Color(0xFFB36A5E),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.43f, h * 0.45f),
            size = Size(w * 0.14f, h * 0.09f),
            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ClayInvestmentIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(60.dp)) {
        val w = size.width
        val h = size.height

        // 3D clay bars
        val barColors = listOf(Color(0xFFFFB454), Color(0xFF7FD9B5), Color(0xFF8FD3F4))
        val barHeights = listOf(0.28f, 0.42f, 0.58f)
        barHeights.forEachIndexed { idx, hf ->
            val bx = w * (0.14f + idx * 0.24f)
            val by = h * (0.84f - hf)
            drawRoundRect(
                color = barColors[idx],
                topLeft = Offset(bx, by),
                size = Size(w * 0.17f, h * hf),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            // Specular highlight
            drawRoundRect(
                color = Color.White.copy(alpha = 0.35f),
                topLeft = Offset(bx + w * 0.02f, by + h * 0.03f),
                size = Size(w * 0.05f, (h * hf * 0.7f).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(w * 0.03f)
            )
        }

        // Upward growth arrow
        val arrowPath = Path().apply {
            moveTo(w * 0.15f, h * 0.56f)
            lineTo(w * 0.45f, h * 0.38f)
            lineTo(w * 0.62f, h * 0.46f)
            lineTo(w * 0.85f, h * 0.18f)
        }
        drawPath(
            path = arrowPath,
            color = Color(0xFF6A3BB8),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        )
        // Arrow head
        val head = Path().apply {
            moveTo(w * 0.88f, h * 0.15f)
            lineTo(w * 0.71f, h * 0.17f)
            lineTo(w * 0.83f, h * 0.32f)
            close()
        }
        drawPath(head, color = Color(0xFF6A3BB8))
    }
}

@Composable
fun ClaySavingsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(60.dp)) {
        val w = size.width
        val h = size.height

        // Gold coin dropping in
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFEB99), Color(0xFFF5B727)),
                center = Offset(w * 0.47f, h * 0.22f),
                radius = w * 0.13f
            ),
            radius = w * 0.12f,
            center = Offset(w * 0.50f, h * 0.24f)
        )

        // Piggy legs
        drawRoundRect(
            color = Color(0xFF1F9D55),
            topLeft = Offset(w * 0.28f, h * 0.74f),
            size = Size(w * 0.11f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        drawRoundRect(
            color = Color(0xFF1F9D55),
            topLeft = Offset(w * 0.58f, h * 0.74f),
            size = Size(w * 0.11f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.04f)
        )

        // Piggy body (3D teal-green clay)
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF4CD48B), Color(0xFF1F9D55))
            ),
            topLeft = Offset(w * 0.16f, h * 0.36f),
            size = Size(w * 0.68f, h * 0.46f)
        )

        // Snout
        drawOval(
            color = Color(0xFF7CE8AE),
            topLeft = Offset(w * 0.74f, h * 0.50f),
            size = Size(w * 0.14f, h * 0.18f)
        )

        // Coin slot
        drawRoundRect(
            color = Color(0xFF145932),
            topLeft = Offset(w * 0.41f, h * 0.39f),
            size = Size(w * 0.18f, h * 0.045f),
            cornerRadius = CornerRadius(w * 0.02f)
        )

        // Eye & highlight
        drawCircle(color = Color(0xFF143D26), radius = w * 0.03f, center = Offset(w * 0.67f, h * 0.49f))
        drawOval(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.26f, h * 0.44f),
            size = Size(w * 0.24f, h * 0.08f)
        )
    }
}

@Composable
fun ClayBillsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(60.dp)) {
        val w = size.width
        val h = size.height

        // Back card
        drawRoundRect(
            color = Color(0xFF5FAEE3),
            topLeft = Offset(w * 0.20f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.10f)
        )

        // Front receipt sheet
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD8F0FF))
            ),
            topLeft = Offset(w * 0.25f, h * 0.21f),
            size = Size(w * 0.52f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.10f)
        )

        // Lines on receipt
        val lineColor = Color(0xFF6A3BB8).copy(alpha = 0.6f)
        drawRoundRect(
            color = lineColor,
            topLeft = Offset(w * 0.34f, h * 0.34f),
            size = Size(w * 0.32f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f)
        )
        drawRoundRect(
            color = lineColor.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.34f, h * 0.47f),
            size = Size(w * 0.26f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFFF9A8C9),
            topLeft = Offset(w * 0.34f, h * 0.62f),
            size = Size(w * 0.20f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f)
        )

        // Floating yellow coin badge
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFEB99), Color(0xFFF5B727))
            ),
            radius = w * 0.14f,
            center = Offset(w * 0.76f, h * 0.68f)
        )
    }
}

@Composable
fun PromoPhoneCoinIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(72.dp)) {
        val w = size.width
        val h = size.height

        // Phone body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF6A3BB8), Color(0xFF3B1A6E))
            ),
            topLeft = Offset(w * 0.32f, h * 0.10f),
            size = Size(w * 0.46f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.12f)
        )

        // Screen
        drawRoundRect(
            color = Color(0xFFF4ECFF),
            topLeft = Offset(w * 0.37f, h * 0.17f),
            size = Size(w * 0.36f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.08f)
        )

        // Purple badge inside phone
        drawCircle(
            color = Color(0xFF8C5CE6),
            radius = w * 0.10f,
            center = Offset(w * 0.55f, h * 0.44f)
        )

        // Floating gold coins
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF0A8), Color(0xFFF5B727))
            ),
            radius = w * 0.13f,
            center = Offset(w * 0.26f, h * 0.65f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF0A8), Color(0xFFF5B727))
            ),
            radius = w * 0.09f,
            center = Offset(w * 0.79f, h * 0.30f)
        )
    }
}
