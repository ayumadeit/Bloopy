package com.ayush.bloopy.game.models

import androidx.compose.ui.graphics.Color
import com.ayush.bloopy.theme.BloopyColors

enum class RingColor(
    val fill: Color,
    val highlight: Color,
    val shadow: Color
) {
    PINK(
        fill = BloopyColors.BubblePink,
        highlight = Color(0xFFFFD3E7),
        shadow = Color(0xFFD66A9A)
    ),
    YELLOW(
        fill = BloopyColors.SunshineYellow,
        highlight = Color(0xFFFFF0AC),
        shadow = Color(0xFFD6A827)
    ),
    GREEN(
        fill = BloopyColors.MintGreen,
        highlight = Color(0xFFD5F9E7),
        shadow = Color(0xFF54B684)
    ),
    ORANGE(
        fill = BloopyColors.RingOrange,
        highlight = Color(0xFFFFC9A0),
        shadow = Color(0xFFD46B25)
    ),
    BLUE(
        fill = BloopyColors.AquaBlue,
        highlight = Color(0xFFCFF7FC),
        shadow = Color(0xFF339AB3)
    )
}

data class RingEntity(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val angle: Float = 0f,
    val angularVelocity: Float = 0f,
    val radius: Float = 0.056f,
    val color: RingColor,
    val isOnPeg: Boolean = false,
    val pegIndex: Int? = null
)

data class PegEntity(
    val index: Int,
    val x: Float,
    val baseY: Float,
    val topY: Float,
    val width: Float = 0.032f
)

data class BubbleParticle(
    val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    val speedY: Float,
    val wobblePhase: Float,
    val alpha: Float
)

data class LevelConfig(
    val levelNumber: Int,
    val title: String,
    val ringCount: Int,
    val targetRings: Int,
    val gravityScale: Float = 1.0f,
    val jetStrengthScale: Float = 1.0f
)

object BloopyLevels {
    val all: List<LevelConfig> = listOf(
        LevelConfig(1, "Shallow Splash", ringCount = 6, targetRings = 4, gravityScale = 0.95f, jetStrengthScale = 1.0f),
        LevelConfig(2, "Bubble Drift", ringCount = 8, targetRings = 6, gravityScale = 1.0f, jetStrengthScale = 1.02f),
        LevelConfig(3, "Tide Pool Toss", ringCount = 10, targetRings = 8, gravityScale = 1.05f, jetStrengthScale = 1.05f),
        LevelConfig(4, "Coral Swirl", ringCount = 12, targetRings = 10, gravityScale = 1.12f, jetStrengthScale = 1.08f),
        LevelConfig(5, "Aqua Arcade", ringCount = 14, targetRings = 12, gravityScale = 1.18f, jetStrengthScale = 1.12f)
    )

    fun getLevel(number: Int): LevelConfig =
        all.firstOrNull { it.levelNumber == number } ?: all.first()
}
