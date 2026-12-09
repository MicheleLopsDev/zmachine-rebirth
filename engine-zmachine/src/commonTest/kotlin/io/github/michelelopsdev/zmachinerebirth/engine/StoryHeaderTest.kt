package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StoryHeaderTest {
    // Un header scritto a mano con i valori di Zork I r88, senza usare il file del gioco.
    private fun zorkOneLikeHeader(): ByteArray {
        val story = ByteArray(HEADER_SIZE)
        story[0x00] = 3
        writeWord(story, 0x02, 88)
        writeWord(story, 0x04, 0x4E37)
        writeWord(story, 0x06, 0x4F05)
        writeWord(story, 0x08, 0x3B21)
        writeWord(story, 0x0A, 0x02B0)
        writeWord(story, 0x0C, 0x2271)
        writeWord(story, 0x0E, 0x2E53)
        "840726".encodeToByteArray().copyInto(story, 0x12)
        writeWord(story, 0x18, 0x01F0)
        writeWord(story, 0x1A, 84876 / 2)
        writeWord(story, 0x1C, 0xA129)
        return story
    }

    private fun writeWord(story: ByteArray, address: Int, value: Int) {
        story[address] = (value shr 8).toByte()
        story[address + 1] = value.toByte()
    }

    @Test
    fun `legge versione e release`() {
        val header = readStoryHeader(zorkOneLikeHeader())
        assertEquals(3, header.version)
        assertEquals(88, header.release)
    }

    @Test
    fun `legge il serial come testo`() {
        assertEquals("840726", readStoryHeader(zorkOneLikeHeader()).serial)
    }

    @Test
    fun `legge i puntatori delle tabelle`() {
        val header = readStoryHeader(zorkOneLikeHeader())
        assertEquals(0x4E37, header.highMemory)
        assertEquals(0x4F05, header.initialPc)
        assertEquals(0x3B21, header.dictionary)
        assertEquals(0x02B0, header.objectTable)
        assertEquals(0x2271, header.globalVariables)
        assertEquals(0x2E53, header.staticMemory)
        assertEquals(0x01F0, header.abbreviations)
    }

    @Test
    fun `in versione 3 la lunghezza dichiarata va moltiplicata per 2`() {
        assertEquals(84876, readStoryHeader(zorkOneLikeHeader()).fileLength)
    }

    @Test
    fun `i byte sopra 127 non diventano negativi`() {
        assertEquals(0xA129, readStoryHeader(zorkOneLikeHeader()).checksum)
    }

    @Test
    fun `un file piu corto dell'header viene rifiutato`() {
        assertFailsWith<IllegalArgumentException> { readStoryHeader(ByteArray(10)) }
    }
}
