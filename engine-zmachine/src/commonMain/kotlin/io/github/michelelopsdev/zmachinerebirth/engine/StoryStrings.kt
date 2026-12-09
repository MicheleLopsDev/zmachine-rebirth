package io.github.michelelopsdev.zmachinerebirth.engine

// I quattro posti in cui la storia tiene il testo da tradurre (docs/03-traduzione-multilingua.md).
enum class StringKind {
    // Scritto nel codice dopo "print": spesso un pezzo di frase.
    PRINT,
    // Scritto nel codice dopo "print_ret": il gioco va a capo subito dopo, di solito è un messaggio intero.
    PRINT_RET,
    // Nell'area dei testi dopo il codice: descrizioni lunghe stampate con print_paddr.
    HIGH,
    // Il nome breve di un oggetto o di una stanza.
    OBJECT,
}

class StoryString(val address: Int, val kind: StringKind, val text: String, val objectNumber: Int = 0)

private const val OBJECT_TABLE_DEFAULTS = 31 * 2
private const val OBJECT_ENTRY_SIZE = 9

fun extractStrings(story: ByteArray): List<StoryString> {
    val header = readStoryHeader(story)
    require(header.version == 3) { "Per ora l'estrazione dei testi supporta solo la versione 3" }
    val strings = objectNames(story, header).toMutableList()
    val codeEnd = scanCode(story, header, strings)
    strings += highStrings(story, header, codeEnd)
    return strings.sortedBy { it.address }
}

// Le voci degli oggetti finiscono dove inizia la prima tabella delle proprietà.
private fun objectNames(story: ByteArray, header: StoryHeader): List<StoryString> {
    val names = mutableListOf<StoryString>()
    var entry = header.objectTable + OBJECT_TABLE_DEFAULTS
    var firstProperties = Int.MAX_VALUE
    var number = 1
    while (entry < firstProperties) {
        val properties = readWord(story, entry + 7)
        firstProperties = minOf(firstProperties, properties)
        if (readByte(story, properties) > 0) {
            val text = decodeText(story, properties + 1, header.abbreviations).text
            names += StoryString(properties + 1, StringKind.OBJECT, text, number)
        }
        entry += OBJECT_ENTRY_SIZE
        number++
    }
    return names
}

// Le routine sono una dopo l'altra dall'inizio della memoria alta, ognuna a un indirizzo pari.
// Restituisce l'indirizzo dove finisce il codice e inizia l'area dei testi.
private fun scanCode(story: ByteArray, header: StoryHeader, strings: MutableList<StoryString>): Int {
    var address = header.highMemory
    while (true) {
        if (address % 2 == 1) address++
        if (address >= header.fileLength || readByte(story, address) > 15) return address
        val routine = scanRoutine(story, address, header)
        strings += routine.strings
        if (routine.isLast) return routine.end
        address = routine.end
    }
}

private class Routine(val end: Int, val strings: List<StoryString>, val isLast: Boolean)

private fun scanRoutine(story: ByteArray, start: Int, header: StoryHeader): Routine {
    val strings = mutableListOf<StoryString>()
    var address = start + 1 + 2 * readByte(story, start)
    var farthestTarget = address
    var firstEnd = -1
    var stringsAtFirstEnd = 0
    while (true) {
        // Se le istruzioni arrivano in fondo al file, stavamo leggendo testo come se fosse codice:
        // la routine vera finiva al primo return, e da lì inizia l'area dei testi.
        val instruction = if (address < header.fileLength - 2) {
            runCatching { decodeInstruction(story, address, header.abbreviations) }.getOrNull()
        } else {
            null
        }
        if (instruction == null) {
            val end = if (firstEnd > 0) firstEnd else address
            return Routine(end, strings.take(stringsAtFirstEnd), isLast = true)
        }
        instruction.text?.let { text ->
            val kind = if (instruction.number == 3) StringKind.PRINT_RET else StringKind.PRINT
            strings += StoryString(instruction.textAddress, kind, text)
        }
        instruction.target?.let { farthestTarget = maxOf(farthestTarget, it) }
        address = instruction.next
        if (instruction.endsBlock) {
            if (firstEnd < 0) {
                firstEnd = address
                stringsAtFirstEnd = strings.size
            }
            if (address > farthestTarget && looksLikeRoutineStart(story, address, header)) {
                return Routine(address, strings, isLast = false)
            }
        }
    }
}

// Dopo un return può esserci codice che nessuno raggiunge, lasciato dal compilatore di Infocom.
// Una routine nuova inizia a un indirizzo pari, dopo un byte di riempimento a zero, con al massimo 15 variabili.
private fun looksLikeRoutineStart(story: ByteArray, address: Int, header: StoryHeader): Boolean {
    if (address % 2 == 1 && readByte(story, address) != 0) return false
    val start = address + address % 2
    return start < header.fileLength && readByte(story, start) <= 15
}

private fun highStrings(story: ByteArray, header: StoryHeader, codeEnd: Int): List<StoryString> {
    val strings = mutableListOf<StoryString>()
    var address = codeEnd + codeEnd % 2
    while (address < header.fileLength - 1) {
        val decoded = runCatching { decodeText(story, address, header.abbreviations) }.getOrNull() ?: break
        strings += StoryString(address, StringKind.HIGH, decoded.text)
        address = decoded.nextAddress + decoded.nextAddress % 2
    }
    return strings
}
