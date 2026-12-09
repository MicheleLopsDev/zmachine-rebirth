package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DisassemblerTest {
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    @Test
    fun `print legge il testo che segue l'istruzione`() {
        // 0xB2 = print, poi "lamp" codificato come nel dizionario.
        val story = byteArrayOf(0xB2.toByte()) + encodeDictionaryWord("lamp")
        val instruction = decodeInstruction(story, 0, 0)
        assertEquals("lamp", instruction.text)
        assertEquals(1, instruction.textAddress)
        assertEquals(5, instruction.next)
        assertFalse(instruction.endsBlock)
    }

    @Test
    fun `jump calcola la destinazione e chiude il blocco`() {
        // 0x8C = jump con una costante grande: destinazione = istruzione successiva + offset - 2.
        val instruction = decodeInstruction(bytes(0x8C, 0x00, 0x05), 0, 0)
        assertEquals(3 + 5 - 2, instruction.target)
        assertTrue(instruction.endsBlock)
    }

    @Test
    fun `je con un ramo corto ha una destinazione`() {
        // 0x01 = je con due costanti piccole; 0xC5 = ramo se vero, offset corto 5.
        val instruction = decodeInstruction(bytes(0x01, 0x02, 0x03, 0xC5), 0, 0)
        assertEquals(OperandCount.OP2, instruction.count)
        assertEquals(listOf(2, 3), instruction.operands)
        assertEquals(4 + 5 - 2, instruction.target)
    }

    @Test
    fun `un ramo con offset 1 è un return e non un salto`() {
        val instruction = decodeInstruction(bytes(0x01, 0x02, 0x03, 0xC1), 0, 0)
        assertNull(instruction.target)
    }

    @Test
    fun `call in forma variabile salta il byte del risultato`() {
        // 0xE0 = call; tipi: costante grande, costante piccola, poi nessun altro operando.
        val instruction = decodeInstruction(bytes(0xE0, 0x1F, 0x12, 0x34, 0x07, 0x00), 0, 0)
        assertEquals(OperandCount.VAR, instruction.count)
        assertEquals(listOf(0x1234, 7), instruction.operands)
        assertEquals(6, instruction.next)
    }
}
