package io.github.michelelopsdev.zmachinerebirth.engine

// Un oggetto nel testo si scrive come INIZIO testo mostrato PAROLA parola da scrivere nel campo FINE,
// con tre caratteri invisibili dell'area "uso privato" di Unicode, che nessun gioco usa (docs/25-oggetti-evidenziati.md).
const val OBJECT_START = ''
const val OBJECT_WORD = ''
const val OBJECT_END = ''

fun markedObject(shown: String, word: String): String = "$OBJECT_START$shown$OBJECT_WORD$word$OBJECT_END"

// Un oggetto presente: il nome tradotto, le parole con cui il giocatore lo può chiamare
// e quella da scrivere nel campo quando lo si tocca.
class ObjectWords(val name: String, val words: List<String>, val wordForInput: String)

// Marca nel testo il nome e le parole degli oggetti, senza toccare le parti già marcate.
fun markObjectWords(text: String, objects: List<ObjectWords>): String {
    if (objects.isEmpty()) return text
    // Le frasi più lunghe vincono: "sacco marrone" prima di "sacco".
    val phrases = objects
        .flatMap { item -> (listOf(item.name) + item.words).map { it to item.wordForInput } }
        .filter { it.first.length >= 3 }
        .sortedByDescending { it.first.length }
    val result = StringBuilder()
    var index = 0
    while (index < text.length) {
        val start = text.indexOf(OBJECT_START, index)
        val plainEnd = if (start == -1) text.length else start
        result.append(markPlainText(text.substring(index, plainEnd), phrases))
        if (start == -1) break
        val end = text.indexOf(OBJECT_END, start)
        val stop = if (end == -1) text.length else end + 1
        result.append(text, start, stop)
        index = stop
    }
    return result.toString()
}

private fun markPlainText(text: String, phrases: List<Pair<String, String>>): String {
    val normalized = normalize(text)
    val taken = BooleanArray(text.length)
    val found = mutableListOf<Triple<Int, Int, String>>()
    for ((phrase, word) in phrases) {
        val key = normalize(phrase)
        var at = normalized.indexOf(key)
        while (at != -1) {
            val end = at + key.length
            val isWholeWord = (at == 0 || !normalized[at - 1].isLetter()) &&
                (end == normalized.length || !normalized[end].isLetter())
            if (isWholeWord && (at until end).none { taken[it] }) {
                for (position in at until end) taken[position] = true
                found.add(Triple(at, end, word))
            }
            at = normalized.indexOf(key, at + 1)
        }
    }
    if (found.isEmpty()) return text
    val result = StringBuilder()
    var position = 0
    for ((start, end, word) in found.sortedBy { it.first }) {
        result.append(text, position, start)
        result.append(markedObject(text.substring(start, end), word))
        position = end
    }
    result.append(text, position, text.length)
    return result.toString()
}

// Minuscole e senza accenti, un carattere per un carattere: le posizioni restano quelle del testo.
internal fun normalize(text: String): String =
    text.lowercase().map { accents[it] ?: it }.joinToString("")

private val accents = mapOf('à' to 'a', 'è' to 'e', 'é' to 'e', 'ì' to 'i', 'ò' to 'o', 'ó' to 'o', 'ù' to 'u')
