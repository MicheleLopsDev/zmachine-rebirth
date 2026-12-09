package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class StoryChecksumTest {
    @Test
    fun `i byte dell'header non entrano nella somma`() {
        val story = ByteArray(HEADER_SIZE) { 0x7F }
        assertEquals(0, calculateChecksum(story, HEADER_SIZE))
    }

    @Test
    fun `somma i byte dopo l'header`() {
        val story = ByteArray(HEADER_SIZE + 3)
        story[64] = 1
        story[65] = 2
        story[66] = 0xFF.toByte()
        assertEquals(1 + 2 + 255, calculateChecksum(story, story.size))
    }

    @Test
    fun `i byte oltre la lunghezza dichiarata vengono ignorati`() {
        val story = ByteArray(HEADER_SIZE + 4)
        story[64] = 10
        story[65] = 20
        story[66] = 99
        story[67] = 99
        assertEquals(30, calculateChecksum(story, HEADER_SIZE + 2))
    }

    @Test
    fun `la somma tiene solo gli ultimi 16 bit`() {
        val story = ByteArray(HEADER_SIZE + 300) { 0xFF.toByte() }
        assertEquals((300 * 255) % 0x10000, calculateChecksum(story, story.size))
    }
}
