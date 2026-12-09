package com.ayush.bloopy.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayush.bloopy.R
import com.ayush.bloopy.theme.BloopyColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val mascotScale = remember { Animatable(0.65f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            mascotScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650)
            )
        }
        delay(2200L)
        onFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splashBubbles")
    val bubbleDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbleDrift"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BloopyColors.SoftCyan,
                        BloopyColors.AquaBlue.copy(alpha = 0.72f),
                        BloopyColors.Lavender.copy(alpha = 0.65f)
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Floating background bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val specs = listOf(
                Triple(0.15f, 0.22f, 22f),
                Triple(0.84f, 0.18f, 16f),
                Triple(0.24f, 0.78f, 28f),
                Triple(0.76f, 0.72f, 20f),
                Triple(0.52f, 0.12f, 14f),
                Triple(0.10f, 0.52f, 18f),
                Triple(0.90f, 0.48f, 24f)
            )
            for ((xFrac, yBase, rad) in specs) {
                val yFrac = ((yBase - bubbleDrift + 1f) % 1f)
                val center = Offset(size.width * xFrac, size.height * yFrac)
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = rad,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = rad,
                    center = center,
                    style = Stroke(width = 2f)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .alpha(contentAlpha.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bloopy_mascot),
                contentDescription = "Bloopy mascot",
                modifier = Modifier
                    .size(196.dp)
                    .scale(mascotScale.value)
                    .shadow(18.dp, RoundedCornerShape(44.dp))
                    .clip(RoundedCornerShape(44.dp))
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "BLOOPY",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                color = BloopyColors.CreamWhite
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "A little splash of nostalgia.",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = BloopyColors.DeepInk.copy(alpha = 0.82f)
            )
        }
    }
}
