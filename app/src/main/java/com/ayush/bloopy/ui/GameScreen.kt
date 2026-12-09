package com.ayush.bloopy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayush.bloopy.data.UserSettings
import com.ayush.bloopy.game.GameEngine
import com.ayush.bloopy.game.models.BloopyLevels
import com.ayush.bloopy.theme.BloopyColors
import com.ayush.bloopy.ui.components.HandheldPhone

@Composable
fun GameScreen(
    gameEngine: GameEngine,
    settings: UserSettings,
    onButtonClickSound: () -> Unit,
    onBackHome: () -> Unit
) {
    val gameState by gameEngine.state.collectAsStateWithLifecycle()

    // 60 FPS display-synced game loop
    LaunchedEffect(gameState.isPaused, gameState.isLevelComplete) {
        if (gameState.isPaused || gameState.isLevelComplete) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    gameEngine.stepFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BloopyColors.CreamWhite,
                        BloopyColors.SoftCyan.copy(alpha = 0.55f),
                        BloopyColors.Lavender.copy(alpha = 0.25f)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Top Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopHudIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = {
                        onButtonClickSound()
                        onBackHome()
                    }
                )

                Row(
                    modifier = Modifier
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(BloopyColors.CreamWhite.copy(alpha = 0.92f))
                        .border(1.5.dp, BloopyColors.AquaBlue, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "LVL ${gameState.levelConfig.levelNumber}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BloopyColors.OceanBlue
                        )
                        Text(
                            text = "${gameState.ringsLanded}/${gameState.levelConfig.targetRings} Rings",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BloopyColors.DeepInk
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(BloopyColors.SilverTrimMid)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SCORE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BloopyColors.Lavender
                        )
                        Text(
                            text = "${gameState.score}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BloopyColors.DeepInk
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TopHudIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Restart",
                        onClick = {
                            onButtonClickSound()
                            gameEngine.restartLevel()
                        }
                    )
                    TopHudIconButton(
                        icon = if (gameState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = "Pause",
                        onClick = {
                            onButtonClickSound()
                            gameEngine.togglePause()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Virtual Handheld Water-Game Phone (Visual Centerpiece)
            HandheldPhone(
                gameState = gameState,
                skin = settings.selectedSkin,
                hapticsEnabled = settings.hapticsEnabled,
                onLeftButtonChanged = { pressed -> gameEngine.setLeftPressed(pressed) },
                onRightButtonChanged = { pressed -> gameEngine.setRightPressed(pressed) },
                onCenterButtonChanged = { pressed -> gameEngine.setCenterPressed(pressed) },
                onButtonClickSound = onButtonClickSound,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }

        // Pause Overlay
        if (gameState.isPaused) {
            GameOverlayCard(
                title = "Paused",
                subtitle = "Level ${gameState.levelConfig.levelNumber} • ${gameState.levelConfig.title}",
                primaryLabel = "Resume",
                onPrimary = {
                    onButtonClickSound()
                    gameEngine.setPaused(false)
                },
                secondaryLabel = "Restart Level",
                onSecondary = {
                    onButtonClickSound()
                    gameEngine.restartLevel()
                },
                tertiaryLabel = "Back to Home",
                onTertiary = {
                    onButtonClickSound()
                    onBackHome()
                }
            )
        }

        // Level Complete Overlay
        if (gameState.isLevelComplete) {
            val hasNext = gameState.levelConfig.levelNumber < BloopyLevels.all.size
            GameOverlayCard(
                title = "Splash-tastic!",
                subtitle = "Level ${gameState.levelConfig.levelNumber} cleared • Score ${gameState.score}",
                primaryLabel = if (hasNext) "Next Level" else "Play Again",
                onPrimary = {
                    onButtonClickSound()
                    val next = if (hasNext) gameState.levelConfig.levelNumber + 1 else 1
                    gameEngine.startLevel(next)
                },
                secondaryLabel = "Replay Level",
                onSecondary = {
                    onButtonClickSound()
                    gameEngine.restartLevel()
                },
                tertiaryLabel = "Home",
                onTertiary = {
                    onButtonClickSound()
                    onBackHome()
                }
            )
        }
    }
}

@Composable
private fun TopHudIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(BloopyColors.CreamWhite)
            .border(1.5.dp, BloopyColors.AquaBlue, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = BloopyColors.DeepInk,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun GameOverlayCard(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    tertiaryLabel: String,
    onTertiary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .shadow(16.dp, cardShape)
                .clip(cardShape)
                .background(BloopyColors.CreamWhite)
                .border(2.5.dp, BloopyColors.AquaBlue, cardShape)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BloopyColors.DeepInk
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = BloopyColors.SoftInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onPrimary,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloopyColors.OceanBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(primaryLabel, fontWeight = FontWeight.Bold, color = BloopyColors.CreamWhite)
            }
            OutlinedButton(
                onClick = onSecondary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(secondaryLabel, fontWeight = FontWeight.Bold, color = BloopyColors.DeepInk)
            }
            OutlinedButton(
                onClick = onTertiary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(tertiaryLabel, fontWeight = FontWeight.Bold, color = BloopyColors.SoftInk)
            }
        }
    }
}
