package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.HEADER_SIZE
import io.github.michelelopsdev.zmachinerebirth.engine.readStoryHeader
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameLibraryTest {
    private val folder = createTempDirectory("zmr-library").toFile()
    private val library = GameLibrary(folder.path)

    private fun validImport(id: String, story: ByteArray = ByteArray(HEADER_SIZE + 10) { 7 }): ImportResult.Valid {
        val game = SupportedGame(
            id = id,
            title = "Gioco $id",
            archiveSha256 = "",
            storyPathInArchive = "",
            storySha256 = sha256Hex(story),
            version = 3,
            release = 1,
            serial = "000001",
            checksum = "0",
        )
        return ImportResult.Valid(game, story, readStoryHeader(story))
    }

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `la libreria vuota non ha giochi`() {
        assertTrue(library.list().isEmpty())
    }

    @Test
    fun `togliere tutto svuota la libreria`() {
        library.install(validImport("zork1"))
        library.install(validImport("zork2"))
        library.removeAll()
        assertTrue(library.list().isEmpty())
    }

    @Test
    fun `un gioco installato compare pronto nella libreria`() {
        library.install(validImport("zork1"))
        val entry = library.list().single()
        assertEquals("zork1", entry.game.id)
        assertEquals(GameStatus.READY, entry.status)
    }

    @Test
    fun `la storia installata si rilegge uguale`() {
        val story = ByteArray(HEADER_SIZE + 5) { it.toByte() }
        library.install(validImport("zork1", story))
        assertEquals(story.toList(), library.readStory("zork1")?.toList())
    }

    @Test
    fun `reinstallare un gioco lo sovrascrive senza duplicarlo`() {
        library.install(validImport("zork1"))
        val newStory = ByteArray(HEADER_SIZE + 20) { 9 }
        library.install(validImport("zork1", newStory))
        assertEquals(1, library.list().size)
        assertEquals(newStory.toList(), library.readStory("zork1")?.toList())
    }

    @Test
    fun `senza il file della storia il gioco va reimportato`() {
        library.install(validImport("zork1"))
        File(folder, "library/zork1/story.dat").delete()
        assertEquals(GameStatus.NEEDS_REIMPORT, library.list().single().status)
    }

    @Test
    fun `una cartella senza game json viene ignorata`() {
        File(folder, "library/interrotto").mkdirs()
        assertTrue(library.list().isEmpty())
    }

    @Test
    fun `un gioco rimosso sparisce dalla libreria`() {
        library.install(validImport("zork1"))
        library.remove("zork1")
        assertTrue(library.list().isEmpty())
        assertNull(library.readStory("zork1"))
    }
}
