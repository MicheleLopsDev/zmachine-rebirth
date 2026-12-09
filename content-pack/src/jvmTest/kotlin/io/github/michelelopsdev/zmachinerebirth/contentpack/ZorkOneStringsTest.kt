package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.StringKind
import io.github.michelelopsdev.zmachinerebirth.engine.extractStrings
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

// Come ZorkOnePlayTest, gira solo se in local.properties c'è "zmr.zork1.zip".
class ZorkOneStringsTest {
    @Test
    fun `i testi di Zork I r88 si estraggono tutti`() {
        val path = System.getProperty("zmr.zork1.zip")
        if (path == null) {
            println("ZorkOneStringsTest saltato: manca zmr.zork1.zip in local.properties")
            return
        }
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        val strings = extractStrings(game.story)
        val byKind = strings.groupBy { it.kind }

        // Valori misurati sulla release 88: se cambiano, il disassemblatore legge il codice in modo diverso.
        assertEquals(1743, strings.size)
        assertEquals(247, byKind.getValue(StringKind.OBJECT).size)
        assertEquals(598, byKind.getValue(StringKind.PRINT).size)
        assertEquals(513, byKind.getValue(StringKind.PRINT_RET).size)
        assertEquals(385, byKind.getValue(StringKind.HIGH).size)

        val westOfHouse = byKind.getValue(StringKind.OBJECT).single { it.text == "West of House" }
        assertEquals("nome di stanza", westOfHouse.context)
        // "The " da solo è un pezzo di frase: il contesto deve dire che segue il nome di un oggetto.
        assertTrue(byKind.getValue(StringKind.PRINT).any { it.text == "The " && it.context.startsWith("{QUESTO} + <oggetto>") })
        assertTrue(byKind.getValue(StringKind.HIGH).any { it.context == "testo di: basket" })
        assertTrue(byKind.getValue(StringKind.HIGH).any { "Flood Control Dam #3" in it.text })
        assertTrue(byKind.getValue(StringKind.PRINT).any { it.text == "I don't know the word \"" })
    }
}
