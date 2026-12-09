package com.ayush.bloopy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.ayush.bloopy.game.models.BloopyLevels
import com.ayush.bloopy.game.models.BubbleParticle
import com.ayush.bloopy.game.models.PegEntity
import com.ayush.bloopy.game.models.RingColor
import com.ayush.bloopy.game.models.RingEntity
import com.ayush.bloopy.theme.BloopyColors
import com.ayush.bloopy.theme.PhoneSkin
import com.ayush.bloopy.ui.components.HandheldPhone

@Composable
fun CustomiseScreen(
    selectedSkin: PhoneSkin,
    hapticsEnabled: Boolean,
    onSelectSkin: (PhoneSkin) -> Unit,
    onTapSound: () -> Unit,
    onBack: () -> Unit
) {
    val previewState = remember {
        GameUiState(
            levelConfig = BloopyLevels.all.first(),
            pegs = listOf(
                PegEntity(0, 0.36f, 0.80f, 0.42f),
                PegEntity(1, 0.64f, 0.80f, 0.42f)
            ),
            rings = listOf(
                RingEntity(0, 0.36f, 0.72f, angle = 0f, color = RingColor.PINK, isOnPeg = true, pegIndex = 0),
                RingEntity(1, 0.64f, 0.72f, angle = 0f, color = RingColor.YELLOW, isOnPeg = true, pegIndex = 1),
                RingEntity(2, 0.22f, 0.46f, angle = -18f, color = RingColor.GREEN),
                RingEntity(3, 0.52f, 0.32f, angle = 14f, color = RingColor.ORANGE),
                RingEntity(4, 0.78f, 0.54f, angle = 22f, color = RingColor.BLUE)
            ),
            bubbles = listOf(
                BubbleParticle(1, 0.18f, 0.30f, 0.014f, 0f, 0f, 0.55f),
                BubbleParticle(2, 0.48f, 0.58f, 0.011f, 0f, 0f, 0.45f),
                BubbleParticle(3, 0.82f, 0.25f, 0.016f, 0f, 0f, 0.60f)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BloopyColors.CreamWhite,
                        BloopyColors.SoftCyan.copy(alpha = 0.5f),
                        BloopyColors.Lavender.copy(alpha = 0.28f)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(BloopyColors.CreamWhite)
                    .border(1.5.dp, BloopyColors.AquaBlue, CircleShape)
                    .clickable {
                        onTapSound()
                        onBack()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = BloopyColors.DeepInk
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Customise Phone",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BloopyColors.DeepInk
                )
                Text(
                    text = "Pick your favourite nostalgic casing",
                    fontSize = 13.sp,
                    color = BloopyColors.SoftInk
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Virtual Phone Preview
        HandheldPhone(
            gameState = previewState,
            skin = selectedSkin,
            hapticsEnabled = hapticsEnabled,
            onLeftButtonChanged = {},
            onRightButtonChanged = {},
            onCenterButtonChanged = {},
            onButtonClickSound = onTapSound,
            modifier = Modifier
                .weight(1f)
                .aspectRatio(0.56f, matchHeightConstraintsFirst = true)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Skin Swatch Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(206.dp)
        ) {
            items(PhoneSkin.entries) { skin ->
                val isSelected = skin == selectedSkin
                val cardShape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (isSelected) 6.dp else 2.dp, cardShape)
                        .clip(cardShape)
                        .background(BloopyColors.CreamWhite)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.2.dp,
                            color = if (isSelected) BloopyColors.OceanBlue else BloopyColors.SilverTrimMid,
                            shape = cardShape
                        )
                        .clickable {
                            onTapSound()
                            onSelectSkin(skin)
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(skin.bodyHighlight, skin.bodyPrimary, skin.bodyShadow)
                                )
                            )
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = skin.displayName,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = BloopyColors.DeepInk,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
