package com.ayush.bloopy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ayush.bloopy.game.GameUiState
import com.ayush.bloopy.game.models.PegEntity
import com.ayush.bloopy.theme.BloopyColors
import com.ayush.bloopy.theme.PhoneSkin
import kotlin.math.sin

@Composable
fun WaterChamber(
    gameState: GameUiState,
    skin: PhoneSkin,
    modifier: Modifier = Modifier
) {
    val chamberShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .shadow(2.dp, chamberShape)
            .clip(chamberShape)
            .background(skin.bodyShadow.copy(alpha = 0.45f))
            .border(2.5.dp, Color.White.copy(alpha = 0.55f), chamberShape)
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val t = gameState.elapsedSeconds

            // 1. Aquatic water backdrop gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        skin.waterTopColor,
                        BloopyColors.SoftCyan,
                        skin.waterBottomColor,
                        BloopyColors.OceanBlue.copy(alpha = 0.45f)
                    )
                )
            )

            // 2. Nostalgic illustrated underwater backdrop hills & coral accents
            drawAquaticBackdrop(w, h, t)

            // 3. Animated water caustics / gentle ripple waves
            drawWaterRipples(w, h, t)

            // 4. Water jet glow streams when left/right buttons are pressed
            if (gameState.leftButtonPressed) {
                drawJetStream(
                    origin = Offset(w * 0.16f, h * 0.96f),
                    target = Offset(w * 0.34f, h * 0.34f),
                    width = w * 0.14f
                )
            }
            if (gameState.rightButtonPressed) {
                drawJetStream(
                    origin = Offset(w * 0.84f, h * 0.96f),
                    target = Offset(w * 0.66f, h * 0.34f),
                    width = w * 0.14f
                )
            }

            // 5. Two vertical tapered toy pegs + curved bottom crossbar
            drawPegAssembly(
                pegs = gameState.pegs,
                pegColor = skin.pegColor,
                w = w,
                h = h
            )

            // 6. Floating rings (draw free rings first, then on-peg rings neatly)
            for (ring in gameState.rings) {
                if (!ring.isOnPeg) {
                    drawFloatingRing(ring, w, h)
                }
            }
            for (ring in gameState.rings) {
                if (ring.isOnPeg) {
                    drawFloatingRing(ring, w, h)
                }
            }

            // 7. Rising translucent bubbles
            for (bubble in gameState.bubbles) {
                val bx = bubble.x * w
                val by = bubble.y * h
                val br = bubble.radius * minOf(w, h)
                drawCircle(
                    color = Color.White.copy(alpha = bubble.alpha * 0.35f),
                    radius = br,
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = Color.White.copy(alpha = bubble.alpha * 0.85f),
                    radius = br,
                    center = Offset(bx, by),
                    style = Stroke(width = 1.4f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = bubble.alpha),
                    radius = br * 0.28f,
                    center = Offset(bx - br * 0.32f, by - br * 0.32f)
                )
            }

            // 8. Top-left water fill plug & floating air bubble (nostalgic toy detail)
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = w * 0.036f,
                center = Offset(w * 0.075f, h * 0.085f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = w * 0.022f,
                center = Offset(w * 0.075f, h * 0.085f),
                style = Stroke(width = 2f)
            )

            // 9. Subtle glossy glass reflection overlay across chamber pane
            val sheenPath = Path().apply {
                moveTo(w * 0.04f, h * 0.03f)
                lineTo(w * 0.42f, h * 0.03f)
                lineTo(w * 0.16f, h * 0.48f)
                lineTo(w * 0.04f, h * 0.34f)
                close()
            }
            drawPath(
                path = sheenPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.04f)
                    )
                )
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.12f),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawAquaticBackdrop(w: Float, h: Float, time: Float) {
    // Soft distant sea hills
    val backHill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.74f)
        cubicTo(w * 0.28f, h * 0.62f, w * 0.52f, h * 0.80f, w, h * 0.68f)
        lineTo(w, h)
        close()
    }
    drawPath(
        path = backHill,
        color = BloopyColors.OceanBlue.copy(alpha = 0.16f)
    )

    // Soft foreground sandy seabed
    val seabed = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.88f)
        cubicTo(w * 0.30f, h * 0.84f, w * 0.70f, h * 0.92f, w, h * 0.86f)
        lineTo(w, h)
        close()
    }
    drawPath(
        path = seabed,
        color = BloopyColors.CreamWhite.copy(alpha = 0.36f)
    )

    // Gentle swaying kelp silhouettes on left & right edges
    val sway = sin(time * 1.4f) * w * 0.015f
    val leftKelp = Path().apply {
        moveTo(w * 0.09f, h * 0.90f)
        quadraticTo(w * 0.06f + sway, h * 0.74f, w * 0.11f + sway, h * 0.58f)
    }
    drawPath(
        path = leftKelp,
        color = BloopyColors.MintGreen.copy(alpha = 0.45f),
        style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
    )

    val rightKelp = Path().apply {
        moveTo(w * 0.91f, h * 0.89f)
        quadraticTo(w * 0.94f - sway, h * 0.72f, w * 0.89f - sway, h * 0.56f)
    }
    drawPath(
        path = rightKelp,
        color = BloopyColors.MintGreen.copy(alpha = 0.45f),
        style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawWaterRipples(w: Float, h: Float, time: Float) {
    for (row in 0..2) {
        val baseY = h * (0.18f + row * 0.22f)
        val ripplePath = Path()
        val steps = 16
        for (i in 0..steps) {
            val px = w * (i / steps.toFloat())
            val py = baseY + sin(time * 1.8f + i * 0.65f + row) * h * 0.014f
            if (i == 0) ripplePath.moveTo(px, py) else ripplePath.lineTo(px, py)
        }
        drawPath(
            path = ripplePath,
            color = Color.White.copy(alpha = 0.18f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawJetStream(origin: Offset, target: Offset, width: Float) {
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                BloopyColors.SoftCyan.copy(alpha = 0.25f),
                Color.Transparent
            ),
            start = origin,
            end = target
        ),
        start = origin,
        end = target,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawPegAssembly(
    pegs: List<PegEntity>,
    pegColor: Color,
    w: Float,
    h: Float
) {
    if (pegs.size >= 2) {
        val leftX = pegs[0].x * w
        val rightX = pegs[1].x * w
        val crossY = pegs[0].baseY * h - h * 0.06f

        // Connecting toy crossbar between the two pegs (faithful to reference photos)
        val crossbar = Path().apply {
            moveTo(leftX, crossY)
            quadraticTo((leftX + rightX) * 0.5f, crossY + h * 0.04f, rightX, crossY)
        }
        drawPath(
            path = crossbar,
            color = pegColor.copy(alpha = 0.9f),
            style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = w * 0.018f,
            center = Offset((leftX + rightX) * 0.5f, crossY + h * 0.02f)
        )
    }

    for (peg in pegs) {
        val px = peg.x * w
        val baseY = peg.baseY * h
        val topY = peg.topY * h
        val halfBaseW = peg.width * w * 0.62f
        val halfTopW = peg.width * w * 0.22f

        // Peg shadow
        val shadowPath = Path().apply {
            moveTo(px - halfBaseW + 4f, baseY + 3f)
            lineTo(px - halfTopW + 4f, topY + 3f)
            lineTo(px + halfTopW + 4f, topY + 3f)
            lineTo(px + halfBaseW + 4f, baseY + 3f)
            close()
        }
        drawPath(shadowPath, color = Color.Black.copy(alpha = 0.14f))

        // Main tapered plastic peg
        val pegPath = Path().apply {
            moveTo(px - halfBaseW, baseY)
            lineTo(px - halfTopW, topY)
            quadraticTo(px, topY - h * 0.02f, px + halfTopW, topY)
            lineTo(px + halfBaseW, baseY)
            close()
        }
        drawPath(
            path = pegPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    pegColor,
                    Color.White.copy(alpha = 0.65f),
                    pegColor
                ),
                startX = px - halfBaseW,
                endX = px + halfBaseW
            )
        )

        // Subtle ribbed fins on lower peg like reference toy arrows
        drawLine(
            color = Color.White.copy(alpha = 0.4f),
            start = Offset(px, topY + h * 0.04f),
            end = Offset(px, baseY - h * 0.02f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
