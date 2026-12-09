package com.ayush.bloopy.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.ayush.bloopy.game.models.RingEntity

fun DrawScope.drawFloatingRing(
    ring: RingEntity,
    chamberWidth: Float,
    chamberHeight: Float
) {
    val cx = ring.x * chamberWidth
    val cy = ring.y * chamberHeight
    val r = ring.radius * minOf(chamberWidth, chamberHeight)
    val strokeW = r * 0.44f
    val rx = r
    val ry = if (ring.isOnPeg) r * 0.56f else r * 0.86f

    withTransform({
        rotate(degrees = ring.angle, pivot = Offset(cx, cy))
    }) {
        // Soft water shadow behind ring
        drawOval(
            color = Color.Black.copy(alpha = 0.14f),
            topLeft = Offset(cx - rx + r * 0.10f, cy - ry + r * 0.14f),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = strokeW)
        )

        // Outer darker plastic rim for 3D depth
        drawOval(
            color = ring.color.shadow,
            topLeft = Offset(cx - rx, cy - ry + r * 0.05f),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = strokeW)
        )

        // Main glossy ring body
        drawOval(
            color = ring.color.fill,
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = strokeW)
        )

        // Glossy specular highlight along top arc
        drawArc(
            color = ring.color.highlight.copy(alpha = 0.88f),
            startAngle = 205f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(cx - rx + strokeW * 0.14f, cy - ry + strokeW * 0.14f),
            size = Size((rx - strokeW * 0.14f) * 2f, (ry - strokeW * 0.14f) * 2f),
            style = Stroke(width = strokeW * 0.34f, cap = StrokeCap.Round)
        )

        // Tiny bright dot glint
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = strokeW * 0.14f,
            center = Offset(cx - rx * 0.56f, cy - ry * 0.56f)
        )
    }
}
