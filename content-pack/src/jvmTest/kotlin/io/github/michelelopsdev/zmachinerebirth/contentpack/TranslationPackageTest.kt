package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.HEADER_SIZE
import io.github.michelelopsdev.zmachinerebirth.engine.readStoryHeader
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TranslationPackageTest {
    private val folder = createTempDirectory("zmr-packages").toFile()
    private val library = GameLibrary(folder.path)
    private val info = PackInfo("prova", 1, "000001", "it", 1, "Prova in italiano", listOf("Qualcuno"))
    private val strings = """{"game":"prova","release":1,"serial":"000001","checksum":"0","language":"it","strings":[]}"""

    private fun zip(files: Map<String, String>): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            for ((name, content) in files) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.encodeToByteArray())
                zip.closeEntry()
            }
        }
        return bytes.toByteArray()
    }

    private fun installGame() {
        val story = ByteArray(HEADER_SIZE + 10) { 7 }
        val game = SupportedGame("prova", "Prova", "", "", sha256Hex(story), 3, 1, "000001", "0")
        library.install(ImportResult.Valid(game, story, readStoryHeader(story)))
    }

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `un pacchetto valido installa la traduzione`() {
        installGame()
        val pack = zip(mapOf(PACK_INFO_FILE to packInfoToJson(info), "strings_it.json" to strings))
        assertEquals("it", library.installTranslation(pack)?.language)
        assertEquals("it", library.list().single().game.language)
        assertEquals("it", library.readChosenTranslation("prova")?.language)
    }

    @Test
    fun `un pacchetto senza pack json viene rifiutato`() {
        installGame()
        assertNull(library.installTranslation(zip(mapOf("strings_it.json" to strings))))
    }

    @Test
    fun `un pacchetto che dichiara un'altra versione viene rifiutato`() {
        installGame()
        val pack = zip(mapOf(PACK_INFO_FILE to packInfoToJson(info.copy(release = 2)), "strings_it.json" to strings))
        assertNull(readTranslationPackage(pack))
    }

    @Test
    fun `togliere la traduzione lascia il gioco`() {
        installGame()
        library.installTranslation(strings.encodeToByteArray())
        library.removeTranslation("prova")
        assertNull(library.readChosenTranslation("prova"))
        assertNull(library.list().single().game.language)
    }

    @Test
    fun `scegliere l'inglese tiene la traduzione per dopo`() {
        installGame()
        library.installTranslation(strings.encodeToByteArray())
        assertTrue(library.chooseLanguage("prova", null))
        assertNull(library.readChosenTranslation("prova"))
        assertTrue(library.chooseLanguage("prova", "it"))
        assertEquals("it", library.readChosenTranslation("prova")?.language)
        assertFalse(library.chooseLanguage("prova", "es"))
    }

    @Test
    fun `reimportare il gioco tiene la lingua scelta`() {
        installGame()
        library.installTranslation(strings.encodeToByteArray())
        installGame()
        assertEquals("it", library.list().single().game.language)
    }

    @Test
    fun `una nuova lingua prende il posto della precedente`() {
        installGame()
        library.installTranslation(strings.encodeToByteArray())
        library.installTranslation(strings.replace("\"it\"", "\"es\"").encodeToByteArray())
        assertEquals("es", library.list().single().game.language)
        assertNull(library.readTranslation("prova", "it"))
    }
}
