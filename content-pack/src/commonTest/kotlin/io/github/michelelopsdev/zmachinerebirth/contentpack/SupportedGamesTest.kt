package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlin.test.Test
import kotlin.test.assertEquals

class SupportedGamesTest {
    @Test
    fun `il file dei giochi supportati contiene Zork I release 88`() {
        val zorkOne = loadSupportedGames().single { it.id == "zork1" }
        assertEquals(88, zorkOne.release)
        assertEquals("840726", zorkOne.serial)
        assertEquals("a129", zorkOne.checksum)
    }

    @Test
    fun `legge un gioco scritto in JSON`() {
        val json = """
            [{"id": "prova", "title": "Prova", "archiveSha256": "aa", "storyPathInArchive": "a/b.dat",
              "storySha256": "bb", "version": 3, "release": 1, "serial": "000001", "checksum": "00ff"}]
        """
        val game = parseSupportedGames(json).single()
        assertEquals("prova", game.id)
        assertEquals(0xFF, game.checksum.toInt(16))
    }
}
