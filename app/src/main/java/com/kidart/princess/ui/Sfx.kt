package com.kidart.princess.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/** Short UI sounds from assets/sounds/<name>.wav. Missing files are skipped. */
class Sfx(context: Context, private val settings: Settings) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        ).build()

    private val ids: Map<String, Int> = (context.assets.list("sounds") ?: emptyArray())
        .filter { it.endsWith(".wav") }
        .associate { name -> name.removeSuffix(".wav") to context.assets.openFd("sounds/$name").use { pool.load(it, 1) } }

    fun play(name: String, volume: Float = 0.6f) {
        if (!settings.sound) return
        ids[name]?.let { pool.play(it, volume, volume, 1, 0, 1f) }
    }

    fun release() = pool.release()

    companion object {
        const val TAP = "tap"
        const val POP = "pop"
        const val FILL = "fill"
        const val MAGIC = "magic"
        const val TADA = "tada"
        const val STICKER = "sticker"
    }
}
