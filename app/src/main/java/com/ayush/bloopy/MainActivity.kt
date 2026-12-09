package com.ayush.bloopy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayush.bloopy.audio.SoundEffectsManager
import com.ayush.bloopy.data.BloopyPreferences
import com.ayush.bloopy.data.UserSettings
import com.ayush.bloopy.game.GameEngine
import com.ayush.bloopy.theme.BloopyTheme
import com.ayush.bloopy.ui.CustomiseScreen
import com.ayush.bloopy.ui.GameScreen
import com.ayush.bloopy.ui.HomeScreen
import com.ayush.bloopy.ui.SplashScreen
import kotlinx.coroutines.launch

private enum class BloopyRoute {
    SPLASH,
    HOME,
    GAME,
    CUSTOMISE
}

class MainActivity : ComponentActivity() {

    private lateinit var preferences: BloopyPreferences
    private lateinit var soundEffects: SoundEffectsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = BloopyPreferences(applicationContext)
        soundEffects = SoundEffectsManager(applicationContext)

        setContent {
            BloopyTheme {
                val scope = rememberCoroutineScope()
                val settings by preferences.settingsFlow.collectAsStateWithLifecycle(
                    initialValue = UserSettings()
                )

                LaunchedEffect(settings.soundEnabled) {
                    soundEffects.isSoundEnabled = settings.soundEnabled
                }

                val gameEngine = remember {
                    GameEngine(
                        onRingScored = {
                            soundEffects.playRingScore()
                        },
                        onLevelCompleted = { score, nextLevel ->
                            soundEffects.playBubblePop()
                            scope.launch {
                                preferences.recordScoreAndLevel(score, nextLevel)
                            }
                        }
                    )
                }

                var currentRoute by remember { mutableStateOf(BloopyRoute.SPLASH) }

                BackHandler(enabled = currentRoute == BloopyRoute.GAME || currentRoute == BloopyRoute.CUSTOMISE) {
                    currentRoute = BloopyRoute.HOME
                }

                Crossfade(
                    targetState = currentRoute,
                    animationSpec = tween(durationMillis = 280),
                    label = "bloopyNav"
                ) { route ->
                    when (route) {
                        BloopyRoute.SPLASH -> {
                            SplashScreen(
                                onFinished = {
                                    currentRoute = BloopyRoute.HOME
                                }
                            )
                        }

                        BloopyRoute.HOME -> {
                            HomeScreen(
                                settings = settings,
                                onPlayLevel = { level ->
                                    gameEngine.startLevel(level)
                                    currentRoute = BloopyRoute.GAME
                                },
                                onOpenCustomise = {
                                    currentRoute = BloopyRoute.CUSTOMISE
                                },
                                onToggleSound = { enabled ->
                                    scope.launch { preferences.setSoundEnabled(enabled) }
                                },
                                onToggleHaptics = { enabled ->
                                    scope.launch { preferences.setHapticsEnabled(enabled) }
                                },
                                onUiTapSound = {
                                    soundEffects.playButtonClick()
                                }
                            )
                        }

                        BloopyRoute.GAME -> {
                            GameScreen(
                                gameEngine = gameEngine,
                                settings = settings,
                                onButtonClickSound = {
                                    soundEffects.playButtonClick()
                                },
                                onBackHome = {
                                    currentRoute = BloopyRoute.HOME
                                }
                            )
                        }

                        BloopyRoute.CUSTOMISE -> {
                            CustomiseScreen(
                                selectedSkin = settings.selectedSkin,
                                hapticsEnabled = settings.hapticsEnabled,
                                onSelectSkin = { skin ->
                                    scope.launch { preferences.setSelectedSkin(skin) }
                                },
                                onTapSound = {
                                    soundEffects.playButtonClick()
                                },
                                onBack = {
                                    currentRoute = BloopyRoute.HOME
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        soundEffects.release()
        super.onDestroy()
    }
}
