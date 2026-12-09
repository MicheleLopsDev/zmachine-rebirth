package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.HEADER_SIZE
import io.github.michelelopsdev.zmachinerebirth.engine.calculateChecksum
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

// Usa un gioco finto costruito nel test, così non serve nessun file originale.
class GameImporterTest {
    private val storyPath = "game/data/story.dat"
    private val story = fakeStory()
    private val archive = zipOf(storyPath to story, "game/save/story.dat" to ByteArray(20))
    private val game = SupportedGame(
        id = "test",
        title = "Gioco di prova",
        archiveSha256 = sha256Hex(archive),
        storyPathInArchive = storyPath,
        storySha256 = sha256Hex(story),
        version = 3,
        release = 1,
        serial = "000001",
        checksum = calculateChecksum(story, story.size).toString(16),
    )

    private fun fakeStory(): ByteArray {
        val story = ByteArray(HEADER_SIZE + 64) { (it % 7).toByte() }
        story[0x00] = 3
        writeWord(story, 0x02, 1)
        "000001".encodeToByteArray().copyInto(story, 0x12)
        writeWord(story, 0x1A, story.size / 2)
        writeWord(story, 0x1C, calculateChecksum(story, story.size))
        return story
    }

    private fun writeWord(story: ByteArray, address: Int, value: Int) {
        story[address] = (value shr 8).toByte()
        story[address + 1] = value.toByte()
    }

    private fun zipOf(vararg entries: Pair<String, ByteArray>): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            for ((path, content) in entries) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(content)
                zip.closeEntry()
            }
        }
        return output.toByteArray()
    }

    @Test
    fun `lo zip supportato viene accettato`() {
        val result = assertIs<ImportResult.Valid>(importGame(archive, listOf(game)))
        assertEquals("test", result.game.id)
        assertEquals(story.toList(), result.story.toList())
    }

    @Test
    fun `il file della storia gia estratto viene accettato`() {
        assertIs<ImportResult.Valid>(importGame(story, listOf(game)))
    }

    @Test
    fun `uno zip sconosciuto viene rifiutato`() {
        val otherArchive = zipOf(storyPath to story, "leggimi.txt" to ByteArray(3))
        assertEquals(ImportResult.Rejected(RejectReason.UNKNOWN_ARCHIVE), importGame(otherArchive, listOf(game)))
    }

    @Test
    fun `uno zip senza il file della storia viene rifiutato`() {
        val archiveWithoutStory = zipOf("game/save/story.dat" to ByteArray(20))
        val gameWithoutStory = game.copy(archiveSha256 = sha256Hex(archiveWithoutStory))
        assertEquals(
            ImportResult.Rejected(RejectReason.MISSING_STORY),
            importGame(archiveWithoutStory, listOf(gameWithoutStory)),
        )
    }

    @Test
    fun `una storia diversa dentro lo zip viene rifiutata`() {
        val gameWithOtherStory = game.copy(storySha256 = sha256Hex(ByteArray(1)))
        assertEquals(
            ImportResult.Rejected(RejectReason.UNKNOWN_STORY),
            importGame(archive, listOf(gameWithOtherStory)),
        )
    }

    @Test
    fun `un file della storia sconosciuto viene rifiutato`() {
        val modifiedStory = story.copyOf().also { it[100] = 99 }
        assertEquals(ImportResult.Rejected(RejectReason.UNKNOWN_STORY), importGame(modifiedStory, listOf(game)))
    }

    @Test
    fun `un header diverso da quello atteso viene rifiutato`() {
        val gameWithOtherRelease = game.copy(release = 2)
        assertEquals(
            ImportResult.Rejected(RejectReason.HEADER_MISMATCH),
            importGame(archive, listOf(gameWithOtherRelease)),
        )
    }
}
