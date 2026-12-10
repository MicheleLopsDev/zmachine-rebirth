package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class EndingsTest {
    @Test
    fun `la desinenza segue il genere dell'oggetto`() {
        assertEquals(" è chiusa.", chooseEndings(" è chius{o|a|i|e}.", Gender.FEMALE))
        assertEquals(" sono aperti.", chooseEndings(" sono apert{o|a|i|e}.", Gender.MALE_PLURAL))
        assertEquals(" sono accese.", chooseEndings(" sono aces{o|a|i|e}.".replace("aces", "acces"), Gender.FEMALE_PLURAL))
    }

    @Test
    fun `senza oggetto si usa il maschile`() {
        assertEquals("Preso.", chooseEndings("Pres{o|a|i|e}.", null))
    }

    @Test
    fun `dopo un a capo l'oggetto di prima non conta`() {
        assertEquals(" è chiusa.\nÈ chiuso.", chooseEndings(" è chius{o|a|i|e}.\nÈ chius{o|a|i|e}.", Gender.FEMALE))
    }

    @Test
    fun `graffe senza quattro forme restano come sono`() {
        assertEquals("{nota} e {a|b}", chooseEndings("{nota} e {a|b}", Gender.FEMALE))
    }
}
