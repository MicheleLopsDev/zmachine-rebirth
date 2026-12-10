package io.github.michelelopsdev.zmachinerebirth

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import io.github.michelelopsdev.zmachinerebirth.ui.GameSound

// I campanellini su Android (docs/33-suono-dei-comandi.md). SoundPool carica i file una volta sola,
// all'avvio, e poi li suona senza ritardo. Il volume è quello dei media del telefono.
class Sounds(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val command = pool.load(context, R.raw.sound_command, 1)
    private val answer = pool.load(context, R.raw.sound_answer, 1)

    fun play(sound: GameSound) {
        val id = if (sound == GameSound.COMMAND) command else answer
        pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun release() = pool.release()
}
