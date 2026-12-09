package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.Gender
import io.github.michelelopsdev.zmachinerebirth.engine.HEADER_SIZE
import io.github.michelelopsdev.zmachinerebirth.engine.readStoryHeader
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class TranslationPackTest {
    private val folder = createTempDirectory("zmr-translation").toFile()
    private val library = GameLibrary(folder.path)

    private fun catalog(release: Int = 1, language: String = "it") = StringCatalog(
        game = "zork1",
        release = release,
        serial = "000001",
        checksum = "0",
        language = language,
        strings = listOf(CatalogString(address = "4e37", kind = "print", text = "Ciao")),
    )

    private fun installGame() {
        val story = ByteArray(HEADER_SIZE + 10) { 7 }
        val game = SupportedGame("zork1", "Zork I", "", "", sha256Hex(story), 3, 1, "000001", "0")
        library.install(ImportResult.Valid(game, story, readStoryHeader(story)))
    }

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `una traduzione per il gioco installato viene salvata e riletta`() {
        installGame()
        assertNotNull(library.installTranslation(catalogToJson(catalog()).encodeToByteArray()))
        assertEquals("Ciao", library.readTranslation("zork1", "it")?.strings?.single()?.text)
    }

    @Test
    fun `una traduzione per un'altra versione viene rifiutata`() {
        installGame()
        assertNull(library.installTranslation(catalogToJson(catalog(release = 2)).encodeToByteArray()))
        assertNull(library.installTranslation(catalogToJson(catalog(language = "../x")).encodeToByteArray()))
        assertNull(library.installTranslation("non è json".encodeToByteArray()))
    }

    @Test
    fun `genere e comandi arrivano all'interprete`() {
        val genders = parseObjectGenders("""{"game":"zork1","language":"it","objects":{"12":"f","40":"mp"}}""")
        val input = parseInputWords(
            """{"game":"zork1","language":"it","ignore":["la"],"alone":{},"words":{"apri":"open"}}""",
        )
        val translation = buildTranslation(catalog(), genders, input)
        assertEquals("Ciao", translation.texts[0x4e37])
        assertEquals(Gender.FEMALE, translation.genders[12])
        assertEquals(Gender.MALE_PLURAL, translation.genders[40])
        assertEquals("open door", translation.commands.toEnglish("apri la door"))
    }

    @Test
    fun `le risorse italiane di Zork I si leggono`() {
        val translation = loadTranslation(catalog())
        assertEquals("open", translation.commands.toEnglish("apri"))
    }
}
