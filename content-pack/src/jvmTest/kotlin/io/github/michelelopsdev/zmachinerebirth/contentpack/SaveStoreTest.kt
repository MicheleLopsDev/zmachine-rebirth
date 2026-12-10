package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SaveStoreTest {
    private val folder = createTempDirectory("zmr-saves").toFile()
    private val saves = SaveStore(folder.path)

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `il salvataggio del gioco si rilegge uguale`() {
        saves.save("zork1", byteArrayOf(1, 2, 3))
        assertEquals(listOf<Byte>(1, 2, 3), saves.load("zork1")?.toList())
    }

    @Test
    fun `il salvataggio automatico conserva stato e testo`() {
        saves.writeAutosave("zork1", byteArrayOf(4), "West of House")
        val autosave = saves.readAutosave("zork1")
        assertEquals(listOf<Byte>(4), autosave?.state?.toList())
        assertEquals("West of House", autosave?.transcript)
    }

    @Test
    fun `cancellare il salvataggio automatico lascia quello del gioco`() {
        saves.save("zork1", byteArrayOf(1))
        saves.writeAutosave("zork1", byteArrayOf(4), "testo")
        saves.deleteAutosave("zork1")
        assertNull(saves.readAutosave("zork1"))
        assertEquals(listOf<Byte>(1), saves.load("zork1")?.toList())
    }

    @Test
    fun `le impostazioni si scrivono e si rileggono`() {
        val path = "${folder.path}/settings.properties"
        writeSettings(path, mapOf("lastGameId" to "zork1"))
        assertEquals("zork1", readSettings(path)["lastGameId"])
    }

    @Test
    fun `cancellare tutto toglie i salvataggi di ogni gioco`() {
        saves.save("zork1", byteArrayOf(1))
        saves.writeAutosave("zork2", byteArrayOf(2), "testo")
        saves.deleteAll()
        assertNull(saves.load("zork1"))
        assertNull(saves.readAutosave("zork2"))
    }

    @Test
    fun `cancellare un gioco lascia i salvataggi degli altri`() {
        saves.save("zork1", byteArrayOf(1))
        saves.save("zork2", byteArrayOf(2))
        saves.deleteGame("zork1")
        assertNull(saves.load("zork1"))
        assertEquals(listOf<Byte>(2), saves.load("zork2")?.toList())
    }
}
