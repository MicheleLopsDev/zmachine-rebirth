package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

// Piccoli programmi Z-Machine scritti a mano: l'header minimo e le istruzioni a partire da 0x100.
class ZMachineTest {
    private fun storyWithCode(vararg code: Int): ByteArray {
        val story = ByteArray(0x200)
        story[0x00] = 3
        writeWord(story, 0x06, 0x100)
        writeWord(story, 0x0C, 0x40)
        for ((index, byte) in code.withIndex()) {
            story[0x100 + index] = byte.toByte()
        }
        return story
    }

    @Test
    fun `stampa un testo e termina`() {
        val text = encodeDictionaryWord("hi").map { it.toInt() and 0xFF }
        // print "hi", new_line, quit
        val story = storyWithCode(0xB2, *text.toIntArray(), 0xBB, 0xBA)
        val machine = ZMachine(story)
        assertEquals(RunState.FINISHED, machine.run())
        assertEquals("hi\n", machine.takeOutput())
    }

    @Test
    fun `somma due numeri e stampa il risultato`() {
        // add 2 3 -> stack, print_num stack, quit
        val story = storyWithCode(0x14, 2, 3, 0x00, 0xE6, 0xBF, 0x00, 0xBA)
        val machine = ZMachine(story)
        machine.run()
        assertEquals("5", machine.takeOutput())
    }

    @Test
    fun `i numeri negativi si stampano con il segno`() {
        // sub 2 5 -> stack, print_num stack, quit
        val story = storyWithCode(0x15, 2, 5, 0x00, 0xE6, 0xBF, 0x00, 0xBA)
        val machine = ZMachine(story)
        machine.run()
        assertEquals("-3", machine.takeOutput())
    }
}
