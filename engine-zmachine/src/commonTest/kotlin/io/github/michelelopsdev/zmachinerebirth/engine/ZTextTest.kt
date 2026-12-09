package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class ZTextTest {
    @Test
    fun `una parola codificata si decodifica uguale`() {
        val memory = encodeDictionaryWord("lamp")
        assertEquals("lamp", decodeText(memory, 0, 0).text)
    }

    @Test
    fun `la punteggiatura passa dall'alfabeto A2`() {
        val memory = encodeDictionaryWord("a,b")
        assertEquals("a,b", decodeText(memory, 0, 0).text)
    }

    @Test
    fun `il testo finisce alla parola con il bit alto`() {
        val memory = encodeDictionaryWord("abcdef")
        assertEquals(4, decodeText(memory, 0, 0).nextAddress)
    }
}
