package io.github.michelelopsdev.zmachinerebirth.extractor

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SoundMakerTest {
    @Test
    fun `il wav ha l'intestazione giusta e dura meno di un secondo`() {
        val wav = wavBytes(bellSamples(commandSound))
        assertEquals("RIFF", wav.copyOfRange(0, 4).decodeToString())
        assertEquals("WAVE", wav.copyOfRange(8, 12).decodeToString())
        val seconds = (wav.size - 44) / 2.0 / 22050
        assertTrue(seconds in 0.3..1.0, "durata $seconds")
    }

    @Test
    fun `i campioni non superano il massimo`() {
        for (sound in listOf(commandSound, answerSound)) {
            assertTrue(bellSamples(sound).all { it in -1.0..1.0 })
        }
    }
}
