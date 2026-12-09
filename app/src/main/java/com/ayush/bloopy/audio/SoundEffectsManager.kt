package com.ayush.bloopy.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.ayush.bloopy.R

class SoundEffectsManager(context: Context) {
    private val soundPool: SoundPool
    private val clickSoundId: Int
    private val bubbleSoundId: Int
    private val scoreSoundId: Int

    @Volatile
    var isSoundEnabled: Boolean = true

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attributes)
            .build()

        clickSoundId = soundPool.load(context, R.raw.btn_click, 1)
        bubbleSoundId = soundPool.load(context, R.raw.bubble_pop, 1)
        scoreSoundId = soundPool.load(context, R.raw.ring_score, 1)
    }

    fun playButtonClick() {
        if (!isSoundEnabled) return
        soundPool.play(clickSoundId, 0.55f, 0.55f, 1, 0, 1.0f)
    }

    fun playBubblePop() {
        if (!isSoundEnabled) return
        soundPool.play(bubbleSoundId, 0.45f, 0.45f, 1, 0, 1.0f)
    }

    fun playRingScore() {
        if (!isSoundEnabled) return
        soundPool.play(scoreSoundId, 0.7f, 0.7f, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}
