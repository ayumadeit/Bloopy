package com.ayush.bloopy.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

@Composable
fun PhysicalButton(
    isPressed: Boolean,
    baseColor: Color,
    darkColor: Color,
    hapticsEnabled: Boolean,
    onPressChanged: (Boolean) -> Unit,
    onClickSound: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    icon: ImageVector? = null,
    iconTint: Color = Color.White.copy(alpha = 0.65f)
) {
    val haptics = LocalHapticFeedback.current
    val currentOnPressChanged by rememberUpdatedState(onPressChanged)
    val currentOnClickSound by rememberUpdatedState(onClickSound)
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "buttonPressOffset"
    )
    val shadowSize by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 5.dp,
        animationSpec = spring(stiffness = 700f),
        label = "buttonShadow"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    currentOnPressChanged(true)
                    currentOnClickSound()
                    if (currentHapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    waitForUpOrCancellation()
                    currentOnPressChanged(false)
                }
            }
    ) {
        // Recessed plastic well / base rim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(darkColor.copy(alpha = 0.85f))
                .border(1.5.dp, Color.Black.copy(alpha = 0.16f), shape)
        )

        // Raised physical button cap that compresses downward on press
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .offset(y = pressOffset)
                .shadow(shadowSize, shape)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.32f),
                            baseColor,
                            darkColor
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.55f), shape),
            contentAlignment = Alignment.Center
        ) {
            // Top glossy dome reflection
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .fillMaxWidth(0.76f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.30f))
            )

            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
