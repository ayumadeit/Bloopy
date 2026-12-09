package com.ayush.bloopy.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BloopyColorScheme = lightColorScheme(
    primary = BloopyColors.Lavender,
    onPrimary = BloopyColors.CreamWhite,
    secondary = BloopyColors.AquaBlue,
    onSecondary = BloopyColors.DeepInk,
    tertiary = BloopyColors.BubblePink,
    onTertiary = BloopyColors.DeepInk,
    background = BloopyColors.CreamWhite,
    onBackground = BloopyColors.DeepInk,
    surface = BloopyColors.CreamWhite,
    onSurface = BloopyColors.DeepInk
)

@Composable
fun BloopyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BloopyColorScheme,
        typography = BloopyTypography,
        content = content
    )
}
