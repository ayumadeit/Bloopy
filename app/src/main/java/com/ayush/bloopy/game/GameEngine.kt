package com.ayush.bloopy.game

import com.ayush.bloopy.game.models.BloopyLevels
import com.ayush.bloopy.game.models.BubbleParticle
import com.ayush.bloopy.game.models.PegEntity
import com.ayush.bloopy.game.models.RingColor
import com.ayush.bloopy.game.models.RingEntity
import com.ayush.bloopy.game.physics.PhysicsInput
import com.ayush.bloopy.game.physics.SimpleWaterSimulation
import com.ayush.bloopy.game.physics.WaterPhysicsEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class GameEngine(
    private val physicsEngine: WaterPhysicsEngine = SimpleWaterSimulation(),
    private val onRingScored: () -> Unit = {},
    private val onLevelCompleted: (score: Int, nextLevel: Int) -> Unit = { _, _ -> }
) {
    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    init {
        startLevel(1)
    }

    fun startLevel(levelNumber: Int) {
        val config = BloopyLevels.getLevel(levelNumber)
        val pegs = listOf(
            PegEntity(index = 0, x = 0.36f, baseY = 0.80f, topY = 0.42f),
            PegEntity(index = 1, x = 0.64f, baseY = 0.80f, topY = 0.42f)
        )

        val colors = RingColor.entries
        val rings = List(config.ringCount) { idx ->
            val spreadX = 0.14f + (idx % 4) * 0.22f + Random.nextFloat() * 0.06f
            val spreadY = 0.62f + (idx / 4) * 0.09f + Random.nextFloat() * 0.04f
            RingEntity(
                id = idx,
                x = spreadX.coerceIn(0.12f, 0.88f),
                y = spreadY.coerceIn(0.24f, 0.84f),
                vx = (Random.nextFloat() - 0.5f) * 0.06f,
                vy = -Random.nextFloat() * 0.04f,
                angle = Random.nextFloat() * 36f - 18f,
                color = colors[idx % colors.size]
            )
        }

        val initialBubbles = List(10) { idx ->
            BubbleParticle(
                id = idx,
                x = 0.10f + Random.nextFloat() * 0.80f,
                y = 0.18f + Random.nextFloat() * 0.72f,
                radius = 0.007f + Random.nextFloat() * 0.011f,
                speedY = 0.14f + Random.nextFloat() * 0.16f,
                wobblePhase = Random.nextFloat() * 6.28f,
                alpha = 0.45f
            )
        }

        _state.value = GameUiState(
            levelConfig = config,
            rings = rings,
            pegs = pegs,
            bubbles = initialBubbles,
            score = 0,
            ringsLanded = 0,
            isPaused = false,
            isLevelComplete = false,
            elapsedSeconds = 0f
        )
    }

    fun restartLevel() {
        startLevel(_state.value.levelConfig.levelNumber)
    }

    fun setPaused(paused: Boolean) {
        _state.update { it.copy(isPaused = paused) }
    }

    fun togglePause() {
        _state.update { it.copy(isPaused = !it.isPaused) }
    }

    fun setLeftPressed(pressed: Boolean) {
        _state.update { it.copy(leftButtonPressed = pressed) }
    }

    fun setRightPressed(pressed: Boolean) {
        _state.update { it.copy(rightButtonPressed = pressed) }
    }

    fun setCenterPressed(pressed: Boolean) {
        _state.update { it.copy(centerButtonPressed = pressed) }
    }

    fun stepFrame(dtSeconds: Float) {
        val current = _state.value
        if (current.isPaused || current.isLevelComplete) return

        val nextElapsed = current.elapsedSeconds + dtSeconds
        val result = physicsEngine.step(
            rings = current.rings,
            bubbles = current.bubbles,
            pegs = current.pegs,
            level = current.levelConfig,
            input = PhysicsInput(
                leftJetActive = current.leftButtonPressed,
                rightJetActive = current.rightButtonPressed,
                centerPulseActive = current.centerButtonPressed
            ),
            dtSeconds = dtSeconds,
            elapsedSeconds = nextElapsed
        )

        val landedCount = result.rings.count { it.isOnPeg }
        val addedScore = result.newlyScoredRings * 100
        val newScore = current.score + addedScore
        val completed = landedCount >= current.levelConfig.targetRings

        if (result.newlyScoredRings > 0) {
            onRingScored()
        }
        if (completed && !current.isLevelComplete) {
            val bonusScore = newScore + 250
            val nextLevel = (current.levelConfig.levelNumber + 1).coerceAtMost(BloopyLevels.all.size)
            _state.value = current.copy(
                rings = result.rings,
                bubbles = result.bubbles,
                score = bonusScore,
                ringsLanded = landedCount,
                isLevelComplete = true,
                elapsedSeconds = nextElapsed
            )
            onLevelCompleted(bonusScore, nextLevel)
            return
        }

        _state.value = current.copy(
            rings = result.rings,
            bubbles = result.bubbles,
            score = newScore,
            ringsLanded = landedCount,
            elapsedSeconds = nextElapsed
        )
    }
}
