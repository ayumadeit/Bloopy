package com.ayush.bloopy.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayush.bloopy.R
import com.ayush.bloopy.data.UserSettings
import com.ayush.bloopy.game.models.BloopyLevels
import com.ayush.bloopy.theme.BloopyColors

@Composable
fun HomeScreen(
    settings: UserSettings,
    onPlayLevel: (Int) -> Unit,
    onOpenCustomise: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onUiTapSound: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var showLevelsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val bobTransition = rememberInfiniteTransition(label = "mascotBob")
    val bobOffsetY by bobTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BloopyColors.CreamWhite,
                        BloopyColors.SoftCyan.copy(alpha = 0.55f),
                        BloopyColors.Lavender.copy(alpha = 0.35f)
                    )
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Best Score badge at top
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(BloopyColors.CreamWhite)
                        .border(1.5.dp, BloopyColors.SunshineYellow, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = BloopyColors.SunshineYellow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Best: ${settings.bestScore}",
                        color = BloopyColors.DeepInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(BloopyColors.CreamWhite)
                        .border(1.5.dp, BloopyColors.AquaBlue, RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = settings.selectedSkin.displayName,
                        color = BloopyColors.OceanBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Centerpiece mascot & logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bloopy_mascot),
                    contentDescription = "Bloopy mascot",
                    modifier = Modifier
                        .size(164.dp)
                        .offset(y = bobOffsetY.dp)
                        .shadow(14.dp, RoundedCornerShape(38.dp))
                        .clip(RoundedCornerShape(38.dp))
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "BLOOPY",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    color = BloopyColors.DeepInk
                )
                Text(
                    text = "A little splash of nostalgia.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BloopyColors.OceanBlue
                )
            }

            // Clean Action Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Large Glossy PLAY Button
                val playShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .shadow(10.dp, playShape, ambientColor = BloopyColors.OceanBlue)
                        .clip(playShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    BloopyColors.AquaBlue,
                                    BloopyColors.OceanBlue
                                )
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.75f), playShape)
                        .clickable {
                            onUiTapSound()
                            onPlayLevel(settings.highestUnlockedLevel)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = BloopyColors.CreamWhite,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PLAY",
                            color = BloopyColors.CreamWhite,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                    }
                }

                // Secondary Row: Levels, Customise, Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeActionCard(
                        label = "Levels",
                        icon = Icons.Rounded.GridView,
                        accent = BloopyColors.MintGreen,
                        onClick = {
                            onUiTapSound()
                            showLevelsDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionCard(
                        label = "Customise",
                        icon = Icons.Rounded.Palette,
                        accent = BloopyColors.BubblePink,
                        onClick = {
                            onUiTapSound()
                            onOpenCustomise()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HomeActionCard(
                        label = "Settings",
                        icon = Icons.Rounded.Settings,
                        accent = BloopyColors.Lavender,
                        onClick = {
                            onUiTapSound()
                            showSettingsDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Attribution & GitHub link
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Made by Ayush Anand · ",
                        color = BloopyColors.OceanBlue.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "github.com/ayumadeit",
                        color = BloopyColors.OceanBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            onUiTapSound()
                            uriHandler.openUri("https://github.com/ayumadeit")
                        }
                    )
                }
            }
        }
    }

    if (showLevelsDialog) {
        AlertDialog(
            onDismissRequest = { showLevelsDialog = false },
            containerColor = BloopyColors.CreamWhite,
            title = {
                Text(
                    text = "Select Level",
                    fontWeight = FontWeight.ExtraBold,
                    color = BloopyColors.DeepInk
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BloopyLevels.all.forEach { lvl ->
                        val unlocked = lvl.levelNumber <= settings.highestUnlockedLevel
                        val rowShape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(
                                    if (unlocked) BloopyColors.SoftCyan.copy(alpha = 0.55f)
                                    else Color.LightGray.copy(alpha = 0.25f)
                                )
                                .clickable(enabled = unlocked) {
                                    onUiTapSound()
                                    showLevelsDialog = false
                                    onPlayLevel(lvl.levelNumber)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Level ${lvl.levelNumber}: ${lvl.title}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (unlocked) BloopyColors.DeepInk else BloopyColors.SoftInk
                                )
                                Text(
                                    text = "Target: ${lvl.targetRings} of ${lvl.ringCount} rings",
                                    fontSize = 12.sp,
                                    color = BloopyColors.SoftInk
                                )
                            }
                            if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = BloopyColors.SoftInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLevelsDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold, color = BloopyColors.OceanBlue)
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = BloopyColors.CreamWhite,
            title = {
                Text(
                    text = "Settings",
                    fontWeight = FontWeight.ExtraBold,
                    color = BloopyColors.DeepInk
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Toy Sound Effects",
                            fontWeight = FontWeight.SemiBold,
                            color = BloopyColors.DeepInk
                        )
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BloopyColors.CreamWhite,
                                checkedTrackColor = BloopyColors.OceanBlue
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Button Haptics",
                            fontWeight = FontWeight.SemiBold,
                            color = BloopyColors.DeepInk
                        )
                        Switch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BloopyColors.CreamWhite,
                                checkedTrackColor = BloopyColors.Lavender
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Done", fontWeight = FontWeight.Bold, color = BloopyColors.OceanBlue)
                }
            }
        )
    }
}

@Composable
private fun HomeActionCard(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .shadow(6.dp, shape, ambientColor = accent)
            .clip(shape)
            .background(BloopyColors.CreamWhite)
            .border(1.5.dp, accent, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = BloopyColors.DeepInk,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = BloopyColors.DeepInk
        )
    }
}
