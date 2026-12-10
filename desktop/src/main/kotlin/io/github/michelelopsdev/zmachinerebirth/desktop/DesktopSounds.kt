package io.github.michelelopsdev.zmachinerebirth.desktop

import io.github.michelelopsdev.zmachinerebirth.ui.GameSound
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

// I campanellini sul PC (docs/33-suono-dei-comandi.md): i WAV si caricano una volta sola, all'avvio.
// Se il PC non ha una scheda audio, non suonano e basta.
class DesktopSounds {
    private val command = loadClip("sound_command.wav")
    private val answer = loadClip("sound_answer.wav")

    fun play(sound: GameSound) {
        val clip = (if (sound == GameSound.COMMAND) command else answer) ?: return
        clip.stop()
        clip.framePosition = 0
        clip.start()
    }

    private fun loadClip(name: String): Clip? = try {
        val bytes = DesktopSounds::class.java.getResourceAsStream("/$name")!!.use { it.readBytes() }
        AudioSystem.getClip().apply { open(AudioSystem.getAudioInputStream(bytes.inputStream())) }
    } catch (exception: Exception) {
        null
    }
}
