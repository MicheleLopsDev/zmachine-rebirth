package io.github.michelelopsdev.zmachinerebirth.extractor

import io.github.michelelopsdev.zmachinerebirth.contentpack.StringCatalog
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import org.apache.commons.csv.CSVPrinter
import java.io.Reader
import java.io.Writer

// Il foglio di traduzione: una riga per testo, da aprire in Google Fogli, LibreOffice o Excel
// (docs/19-foglio-di-traduzione.md).
// Senza "#" un foglio leggerebbe indirizzi come "4e37" come numeri (4 per 10 alla 37).
private const val ADDRESS_PREFIX = "#"
private val COLUMNS = arrayOf("indirizzo", "tipo", "oggetto", "inglese", "contesto", "bozza", "traduzione")

fun writeSheet(catalog: StringCatalog, output: Writer) {
    val format = CSVFormat.DEFAULT.builder().setHeader(*COLUMNS).get()
    CSVPrinter(output, format).use { printer ->
        for (string in catalog.strings) {
            printer.printRecord(
                ADDRESS_PREFIX + string.address,
                string.kind,
                string.objectNumber ?: "",
                string.text,
                string.context ?: "",
                "",
                "",
            )
        }
    }
}

class SheetResult(val catalog: StringCatalog, val translated: Int, val fromDraft: Int, val missing: Int)

// Per ogni testo vale la traduzione rivista, se c'è; altrimenti la bozza; altrimenti resta l'inglese.
fun readSheet(original: StringCatalog, input: Reader, language: String): SheetResult {
    val format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()
    val rows = CSVParser.parse(input, format).use { parser ->
        parser.records.associateBy { it.get("indirizzo").removePrefix(ADDRESS_PREFIX) }
    }
    var translated = 0
    var fromDraft = 0
    var missing = 0
    val strings = original.strings.map { string ->
        val row = rows[string.address]
        val revised = row?.get("traduzione").orEmpty()
        val draft = row?.get("bozza").orEmpty()
        val text = when {
            revised.isNotBlank() -> { translated++; revised }
            draft.isNotBlank() -> { fromDraft++; draft }
            else -> { missing++; string.text }
        }
        string.copy(text = keepSpaces(string.text, text))
    }
    return SheetResult(original.copy(language = language, strings = strings), translated, fromDraft, missing)
}

// Google Translate e i fogli tolgono gli spazi all'inizio e alla fine, ma nei pezzi di frase servono:
// "The " + oggetto deve restare "Il " + oggetto, non "Il" + oggetto.
fun keepSpaces(original: String, translation: String): String {
    val leading = original.takeWhile { it == ' ' || it == '\n' }
    val trailing = original.takeLastWhile { it == ' ' || it == '\n' }
    val core = translation.trim(' ', '\n')
    return if (core.isEmpty()) original else leading + core + trailing
}
