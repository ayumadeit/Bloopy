package com.ayush.bloopy.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ayush.bloopy.theme.PhoneSkin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bloopyDataStore: DataStore<Preferences> by preferencesDataStore(name = "bloopy_prefs")

data class UserSettings(
    val selectedSkin: PhoneSkin = PhoneSkin.LAVENDER_DREAM,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val bestScore: Int = 0,
    val highestUnlockedLevel: Int = 1
)

class BloopyPreferences(private val context: Context) {

    private object Keys {
        val SELECTED_SKIN = stringPreferencesKey("selected_skin")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val BEST_SCORE = intPreferencesKey("best_score")
        val HIGHEST_LEVEL = intPreferencesKey("highest_unlocked_level")
    }

    val settingsFlow: Flow<UserSettings> = context.bloopyDataStore.data.map { prefs ->
        UserSettings(
            selectedSkin = PhoneSkin.fromId(prefs[Keys.SELECTED_SKIN] ?: PhoneSkin.LAVENDER_DREAM.id),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            highestUnlockedLevel = prefs[Keys.HIGHEST_LEVEL] ?: 1
        )
    }

    suspend fun setSelectedSkin(skin: PhoneSkin) {
        context.bloopyDataStore.edit { prefs ->
            prefs[Keys.SELECTED_SKIN] = skin.id
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.bloopyDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.bloopyDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun recordScoreAndLevel(score: Int, unlockedLevel: Int) {
        context.bloopyDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.BEST_SCORE] = score
            }
            val currentLevel = prefs[Keys.HIGHEST_LEVEL] ?: 1
            if (unlockedLevel > currentLevel) {
                prefs[Keys.HIGHEST_LEVEL] = unlockedLevel
            }
        }
    }
}
