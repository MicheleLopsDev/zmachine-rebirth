package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class QuetzalTest {
    private fun story(): ByteArray {
        val story = ByteArray(0x200)
        story[0x00] = 3
        writeWord(story, 0x02, 7)
        "123456".encodeToByteArray().copyInto(story, 0x12)
        writeWord(story, 0x0E, 0x100)
        return story
    }

    private fun header(story: ByteArray) = readStoryHeader(story)

    @Test
    fun `la memoria cambiata e lo stack tornano uguali dopo il salvataggio`() {
        val original = story()
        val memory = original.copyOf().also { it[0x50] = 42; it[0x51] = 7; it[0xFF] = 1 }
        val frames = listOf(CallFrame(0x1234, intArrayOf(5, 6), storeVariable = 3, stackSize = 1))
        val saved = SavedState(pc = 0x4567, memory = memory, frames = frames, stack = listOf(9, 10, 11))

        val restored = assertNotNull(readQuetzal(writeQuetzal(original, header(original), saved), original, header(original)))

        assertEquals(0x4567, restored.pc)
        assertEquals(memory.toList(), restored.memory.toList())
        assertEquals(listOf(9, 10, 11), restored.stack)
        val frame = restored.frames.single()
        assertEquals(0x1234, frame.returnAddress)
        assertEquals(listOf(5, 6), frame.locals.toList())
        assertEquals(3, frame.storeVariable)
        assertEquals(1, frame.stackSize)
    }

    @Test
    fun `un salvataggio di un altro gioco viene rifiutato`() {
        val original = story()
        val data = writeQuetzal(original, header(original), SavedState(0x100, original, emptyList(), emptyList()))
        val other = story().also { writeWord(it, 0x02, 8) }
        assertNull(readQuetzal(data, other, header(other)))
    }

    @Test
    fun `dati che non sono un salvataggio vengono rifiutati`() {
        val original = story()
        assertNull(readQuetzal(ByteArray(20), original, header(original)))
    }
}
