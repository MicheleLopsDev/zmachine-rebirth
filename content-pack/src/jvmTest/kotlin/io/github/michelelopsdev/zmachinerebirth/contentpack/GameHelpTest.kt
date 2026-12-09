package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameHelpTest {
    @Test
    fun `la guida italiana di Zork I si legge e risponde ad aiuto`() {
        val help = assertNotNull(loadGameHelp("zork1", "it"))
        assertTrue(help.isHelpCommand(" Aiuto "))
        assertFalse(help.isHelpCommand("aiuto troll"))
        assertTrue("MOVIMENTO" in help.text())
        assertTrue("nord (n)" in help.text())
    }

    @Test
    fun `la guida inglese risponde a help`() {
        val help = assertNotNull(loadGameHelp("zork1", "en"))
        assertTrue(help.isHelpCommand("HELP"))
        assertFalse(help.isHelpCommand("aiuto"))
        assertTrue("MOVING" in help.text())
    }

    @Test
    fun `senza file di guida non c'è aiuto`() {
        assertNull(loadGameHelp("zork1", "xx"))
    }
}
