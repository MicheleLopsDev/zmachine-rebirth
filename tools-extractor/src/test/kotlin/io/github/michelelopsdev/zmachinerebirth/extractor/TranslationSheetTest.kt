package io.github.michelelopsdev.zmachinerebirth.extractor

import io.github.michelelopsdev.zmachinerebirth.contentpack.CatalogString
import io.github.michelelopsdev.zmachinerebirth.contentpack.StringCatalog
import java.io.StringWriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TranslationSheetTest {
    private val catalog = StringCatalog(
        game = "zork1", release = 88, serial = "840726", checksum = "a129", language = "en",
        strings = listOf(
            CatalogString("10", "print", "The ", context = "{QUESTO} + <oggetto>"),
            CatalogString("20", "print_ret", "It says \"hello\",\nthen stops."),
            CatalogString("30", "object", "brass lantern", objectNumber = 12),
        ),
    )

    private fun sheet(): String = StringWriter().also { writeSheet(catalog, it) }.toString()

    @Test
    fun `il foglio ha intestazione e una riga per testo`() {
        val lines = sheet().lines()
        assertEquals("indirizzo,tipo,oggetto,inglese,contesto,bozza,traduzione", lines[0])
        // Il "#" all'inizio e gli spazi in fondo a "The " fanno mettere i valori tra virgolette.
        assertEquals("\"#10\",print,,\"The \",{QUESTO} + <oggetto>,,", lines[1])
    }

    @Test
    fun `virgolette e a capo tornano uguali`() {
        val result = readSheet(catalog, sheet().reader(), "en")
        assertEquals(catalog.strings, result.catalog.strings)
        assertEquals(3, result.missing)
    }

    @Test
    fun `vale la traduzione, poi la bozza, poi l'inglese`() {
        val filled = """
            indirizzo,tipo,oggetto,inglese,contesto,bozza,traduzione
            #10,print,,The ,,Il,
            30,object,12,brass lantern,,lanterna di ottone,lanterna d'ottone
        """.trimIndent()
        val result = readSheet(catalog, filled.reader(), "it")
        assertEquals("it", result.catalog.language)
        assertEquals("Il ", result.catalog.strings[0].text)
        assertEquals(catalog.strings[1].text, result.catalog.strings[1].text)
        assertEquals("lanterna d'ottone", result.catalog.strings[2].text)
        assertEquals(1, result.translated)
        assertEquals(1, result.fromDraft)
        assertEquals(1, result.missing)
    }

    @Test
    fun `gli spazi dei pezzi di frase restano`() {
        assertEquals(" è aperta.", keepSpaces(" is open.", "è aperta."))
        assertEquals("    ", keepSpaces("    ", ""))
    }
}
