package com.ayush.bloopy.game

import com.ayush.bloopy.game.models.BloopyLevels
import com.ayush.bloopy.game.models.BubbleParticle
import com.ayush.bloopy.game.models.LevelConfig
import com.ayush.bloopy.game.models.PegEntity
import com.ayush.bloopy.game.models.RingEntity

data class GameUiState(
    val levelConfig: LevelConfig = BloopyLevels.all.first(),
    val rings: List<RingEntity> = emptyList(),
    val pegs: List<PegEntity> = emptyList(),
    val bubbles: List<BubbleParticle> = emptyList(),
    val score: Int = 0,
    val ringsLanded: Int = 0,
    val isPaused: Boolean = false,
    val isLevelComplete: Boolean = false,
    val leftButtonPressed: Boolean = false,
    val rightButtonPressed: Boolean = false,
    val centerButtonPressed: Boolean = false,
    val elapsedSeconds: Float = 0f
)
