package com.ayush.bloopy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayush.bloopy.game.GameUiState
import com.ayush.bloopy.theme.BloopyColors
import com.ayush.bloopy.theme.PhoneSkin

@Composable
fun HandheldPhone(
    gameState: GameUiState,
    skin: PhoneSkin,
    hapticsEnabled: Boolean,
    onLeftButtonChanged: (Boolean) -> Unit,
    onRightButtonChanged: (Boolean) -> Unit,
    onCenterButtonChanged: (Boolean) -> Unit,
    onButtonClickSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(38.dp)

    // Outer thick plastic casing with glossy depth
    Box(
        modifier = modifier
            .shadow(16.dp, outerShape, ambientColor = skin.bodyShadow, spotColor = skin.bodyShadow)
            .clip(outerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        skin.bodyHighlight,
                        skin.bodyPrimary,
                        skin.bodyPrimary,
                        skin.bodyShadow
                    )
                )
            )
            .border(
                width = 3.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.25f),
                        skin.bodyShadow
                    )
                ),
                shape = outerShape
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top toy speaker slot & sensor notch + brand crest
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                // Speaker grille
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(58.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(skin.bodyShadow.copy(alpha = 0.55f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
                )
                // Tiny oval LED / sensor accent on upper right
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 10.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(skin.bodyShadow.copy(alpha = 0.45f))
                )
            }

            Text(
                text = "BLOOPY",
                color = skin.brandTextColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.2.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )

            // Recessed transparent water chamber occupying the upper half
            WaterChamber(
                gameState = gameState,
                skin = skin,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.05f)
            )

            // Nostalgic "Water game" imprint beneath the window
            Text(
                text = "Water game",
                color = skin.brandTextColor.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(vertical = 5.dp)
            )

            // Brushed metallic control strip housing the 3 physical toy buttons
            val controlStripShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(controlStripShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                BloopyColors.SilverTrimLight,
                                skin.bezelTrim,
                                BloopyColors.SilverTrimDark
                            )
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), controlStripShape)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large Left physical button
                PhysicalButton(
                    isPressed = gameState.leftButtonPressed,
                    baseColor = skin.buttonPrimary,
                    darkColor = skin.buttonPrimaryDark,
                    hapticsEnabled = hapticsEnabled,
                    onPressChanged = onLeftButtonChanged,
                    onClickSound = onButtonClickSound,
                    icon = Icons.Rounded.KeyboardArrowUp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Smaller Central button
                PhysicalButton(
                    isPressed = gameState.centerButtonPressed,
                    baseColor = skin.centerButtonColor,
                    darkColor = skin.bodyShadow,
                    hapticsEnabled = hapticsEnabled,
                    onPressChanged = onCenterButtonChanged,
                    onClickSound = onButtonClickSound,
                    cornerRadius = 11.dp,
                    icon = Icons.Rounded.WaterDrop,
                    iconTint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier
                        .width(52.dp)
                        .fillMaxHeight(0.86f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Large Right physical button
                PhysicalButton(
                    isPressed = gameState.rightButtonPressed,
                    baseColor = skin.buttonPrimary,
                    darkColor = skin.buttonPrimaryDark,
                    hapticsEnabled = hapticsEnabled,
                    onPressChanged = onRightButtonChanged,
                    onClickSound = onButtonClickSound,
                    icon = Icons.Rounded.KeyboardArrowUp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Miniature decorative QWERTY keyboard
            MiniKeyboard(
                skin = skin,
                onDecorativeKeyTap = onButtonClickSound
            )
        }
    }
}
