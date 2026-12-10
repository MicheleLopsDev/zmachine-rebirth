package io.github.michelelopsdev.zmachinerebirth.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CommandHistoryTest {
    @Test
    fun `senza comandi non c'è niente da ritrovare`() {
        assertNull(CommandHistory().previous())
    }

    @Test
    fun `si torna indietro un comando alla volta e ci si ferma al primo`() {
        val history = CommandHistory(listOf("nord", "apri la cassetta"))
        assertEquals("apri la cassetta", history.previous())
        assertEquals("nord", history.previous())
        assertEquals("nord", history.previous())
    }

    @Test
    fun `dopo un nuovo comando si riparte dal più recente`() {
        val history = CommandHistory(listOf("nord"))
        history.previous()
        history.add("sud")
        assertEquals("sud", history.previous())
    }

    @Test
    fun `comandi vuoti e ripetuti di seguito non si aggiungono`() {
        val history = CommandHistory()
        history.add("guarda")
        history.add("guarda")
        history.add("   ")
        assertEquals("guarda", history.previous())
        assertEquals("guarda", history.previous())
    }

    @Test
    fun `con next si torna avanti fino al campo vuoto`() {
        val history = CommandHistory(listOf("nord", "sud"))
        assertNull(history.next())
        history.previous()
        history.previous()
        assertEquals("sud", history.next())
        assertEquals("", history.next())
        assertNull(history.next())
    }
}
