package com.ayush.bloopy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayush.bloopy.theme.BloopyColors
import com.ayush.bloopy.theme.PhoneSkin

private data class ToyKey(
    val label: String,
    val subLabel: String? = null,
    val weight: Float = 1f
)

private val keyboardRows: List<List<ToyKey>> = listOf(
    listOf(
        ToyKey("Q", "#"), ToyKey("W", "1"), ToyKey("E", "2"), ToyKey("R", "3"),
        ToyKey("T", "("), ToyKey("Y", ")"), ToyKey("U", "_"), ToyKey("I", "-"),
        ToyKey("O", "+"), ToyKey("P", "@")
    ),
    listOf(
        ToyKey("A", "*"), ToyKey("S", "4"), ToyKey("D", "5"), ToyKey("F", "6"),
        ToyKey("G", "/"), ToyKey("H", ":"), ToyKey("J", ";"), ToyKey("K", "'"),
        ToyKey("L", "\""), ToyKey("del")
    ),
    listOf(
        ToyKey("alt"), ToyKey("Z", "7"), ToyKey("X", "8"), ToyKey("C", "9"),
        ToyKey("V", "?"), ToyKey("B", "!"), ToyKey("N", ","), ToyKey("M", "."),
        ToyKey("$"), ToyKey("↵")
    ),
    listOf(
        ToyKey("sym", weight = 1.1f),
        ToyKey("0", weight = 1f),
        ToyKey("space", weight = 3.2f),
        ToyKey("sym", weight = 1.1f),
        ToyKey("aA", weight = 1.1f)
    )
)

@Composable
fun MiniKeyboard(
    skin: PhoneSkin,
    onDecorativeKeyTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 8.dp, topEnd = 8.dp))
            .background(skin.bodyShadow.copy(alpha = 0.25f))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keyboardRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.5.dp)
            ) {
                row.forEach { key ->
                    ToyKeyCap(
                        key = key,
                        skin = skin,
                        onTap = onDecorativeKeyTap,
                        modifier = Modifier.weight(key.weight)
                    )
                }
            }
        }

        // Curved metallic bottom smile trim matching the BlackBerry-style water toy
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, start = 14.dp, end = 14.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            BloopyColors.SilverTrimDark,
                            BloopyColors.SilverTrimLight,
                            BloopyColors.SilverTrimMid,
                            BloopyColors.SilverTrimDark
                        )
                    )
                )
        )
    }
}

@Composable
private fun ToyKeyCap(
    key: ToyKey,
    skin: PhoneSkin,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .height(23.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        skin.keyBg.copy(alpha = 0.92f),
                        skin.keyBg,
                        skin.keyBorder
                    )
                )
            )
            .border(1.dp, skin.keyBorder.copy(alpha = 0.85f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap
            )
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (key.subLabel != null) {
            Text(
                text = key.subLabel,
                color = skin.keyText.copy(alpha = 0.72f),
                fontSize = 6.5.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 7.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 2.dp, top = 1.dp)
            )
        }
        Text(
            text = key.label,
            color = skin.keyText,
            fontSize = if (key.label.length > 2) 8.sp else 9.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
