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

// Il contesto aiuta chi traduce: i testi stampati prima e dopo nella stessa routine,
// oppure, per gli oggetti, se sono stanze o dove si trovano all'inizio del gioco.
class StoryString(
    val address: Int,
    val kind: StringKind,
    val text: String,
    val objectNumber: Int = 0,
    val context: String = "",
)

private const val OBJECT_TABLE_DEFAULTS = 31 * 2
private const val OBJECT_ENTRY_SIZE = 9
private const val CONTEXT_NEIGHBOURS = 2
private const val LABEL_LENGTH = 40
private const val MIN_TEXT_LENGTH = 10

fun extractStrings(story: ByteArray): List<StoryString> {
    val header = readStoryHeader(story)
    require(header.version == 3) { "Per ora l'estrazione dei testi supporta solo la versione 3" }
    val strings = objectNames(story, header).toMutableList()
    val routines = scanCode(story, header)
    val textStart = textAreaStart(story, header, routines, propertyTexts(story, header, mutableMapOf<Int, String>()))
    // Le routine dopo l'inizio dell'area dei testi non sono vere: era testo letto come se fosse codice.
    val paddrContexts = mutableMapOf<Int, String>()
    for (routine in routines.filter { it.start < textStart }) {
        strings += routine.strings
        for ((target, context) in routine.paddrContexts) paddrContexts.putIfAbsent(target, context)
    }
    propertyTexts(story, header, paddrContexts)
    strings += highStrings(story, header, textStart, paddrContexts)
    return strings.sortedBy { it.address }
}

// Il codice finisce dove la scansione non riesce più a leggere istruzioni, ma a volte il testo che segue
// si legge per un po' come codice valido (Zork II e III). Le proprietà degli oggetti aiutano: molte
// puntano a descrizioni. La più bassa che si legge come vero testo dice dove inizia l'area dei testi.
private fun textAreaStart(story: ByteArray, header: StoryHeader, routines: List<Routine>, propertyTargets: Set<Int>): Int {
    val codeStart = routines.firstOrNull()?.start ?: return header.highMemory
    val codeEnd = routines.last().end
    val routineStarts = routines.map { it.start }.toSet()
    val candidates = propertyTargets.filter { it in codeStart until codeEnd }.sorted()
    // Le azioni degli oggetti sono routine: il testo viene dopo l'ultima che non sembra testo.
    val lastAction = candidates.lastOrNull { it in routineStarts && !looksLikeText(story, header, it) } ?: codeStart
    val firstText = candidates.firstOrNull { it > lastAction && looksLikeText(story, header, it) } ?: return codeEnd
    // Le routine trovate dopo il primo testo erano testo letto come codice.
    return routines.filter { it.start < firstText }.maxOfOrNull { it.end }?.coerceAtMost(firstText) ?: firstText
}

// Un testo vero comincia subito dopo la fine di un altro testo (l'ultima parola ha il bit alto)
// e si legge come frasi: comincia con una lettera, almeno due parole, quasi tutte con una vocale.
private fun looksLikeText(story: ByteArray, header: StoryHeader, address: Int): Boolean {
    if (address < 2 || readWord(story, address - 2) and 0x8000 == 0) return false
    val text = runCatching { decodeText(story, address, header.abbreviations).text }.getOrNull() ?: return false
    if (text.length < MIN_TEXT_LENGTH || text.any { it != '\n' && (it < ' ' || it > '~') }) return false
    val first = text.trimStart().firstOrNull() ?: return false
    if (!first.isLetterOrDigit() && first != '"' && first != '(') return false
    val words = text.split(Regex("[^A-Za-z']+")).filter { it.isNotEmpty() }
    val withVowel = words.count { word -> word.any { it.lowercaseChar() in "aeiouy" } }
    return words.size >= 2 && withVowel * 10 >= words.size * 9
}

// Le voci degli oggetti finiscono dove inizia la prima tabella delle proprietà.
private fun objectNames(story: ByteArray, header: StoryHeader): List<StoryString> {
    val objects = ObjectTable(story, header.objectTable, header.abbreviations)
    val numbers = mutableListOf<Int>()
    var entry = header.objectTable + OBJECT_TABLE_DEFAULTS
    var firstProperties = Int.MAX_VALUE
    while (entry < firstProperties) {
        firstProperties = minOf(firstProperties, readWord(story, entry + 7))
        numbers += numbers.size + 1
        entry += OBJECT_ENTRY_SIZE
    }
    // In Zork tutte le stanze sono figlie dello stesso oggetto: quello con più figli.
    val roomsParent = numbers.map { objects.parent(it) }.filter { it != 0 }
        .groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: 0
    return numbers.mapNotNull { number ->
        val properties = readWord(story, header.objectTable + OBJECT_TABLE_DEFAULTS + (number - 1) * OBJECT_ENTRY_SIZE + 7)
        if (readByte(story, properties) == 0) return@mapNotNull null
        val parent = objects.parent(number)
        val parentName = if (parent != 0) objects.name(parent) else ""
        val context = when {
            parent == roomsParent -> "nome di stanza"
            parentName.isNotEmpty() -> "nome di oggetto, all'inizio in: $parentName"
            else -> "nome di oggetto"
        }
        StoryString(properties + 1, StringKind.OBJECT, objects.name(number), number, context)
    }
}

// Le descrizioni delle stanze e molti messaggi degli oggetti non sono nel codice ma in una proprietà
// dell'oggetto, come indirizzo compresso del testo: così si sa a chi appartiene ogni testo lungo.
// Restituisce anche gli indirizzi a cui puntano.
private fun propertyTexts(story: ByteArray, header: StoryHeader, contexts: MutableMap<Int, String>): Set<Int> {
    val targets = mutableSetOf<Int>()
    val objects = ObjectTable(story, header.objectTable, header.abbreviations)
    var entry = header.objectTable + OBJECT_TABLE_DEFAULTS
    var firstProperties = Int.MAX_VALUE
    var number = 1
    while (entry < firstProperties) {
        val properties = readWord(story, entry + 7)
        firstProperties = minOf(firstProperties, properties)
        var address = properties + 1 + readByte(story, properties) * 2
        while (readByte(story, address) != 0) {
            val size = readByte(story, address) / 32 + 1
            if (size == 2) {
                val target = readWord(story, address + 1) * 2
                contexts.putIfAbsent(target, "testo di: ${objects.name(number)}")
                targets += target
            }
            address += 1 + size
        }
        entry += OBJECT_ENTRY_SIZE
        number++
    }
    return targets
}

// Le routine sono una dopo l'altra dall'inizio della memoria alta, ognuna a un indirizzo pari.
// L'ultima finisce dove la scansione pensa che inizi l'area dei testi.
private fun scanCode(story: ByteArray, header: StoryHeader): List<Routine> {
    val routines = mutableListOf<Routine>()
    var address = header.highMemory
    while (true) {
        if (address % 2 == 1) address++
        if (address >= header.fileLength || readByte(story, address) > 15) return routines
        val routine = scanRoutine(story, address, header)
        routines += routine
        if (routine.isLast) return routines
        address = routine.end
    }
}

private class Routine(
    val start: Int,
    val end: Int,
    val strings: List<StoryString>,
    val paddrContexts: Map<Int, String>,
    val isLast: Boolean,
)

// Una stampa del codice, nell'ordine in cui compare; null separa due blocchi dopo un return o un salto.
private class Output(val label: String, val instruction: Instruction, val paddrTarget: Int = -1)

private fun scanRoutine(story: ByteArray, start: Int, header: StoryHeader): Routine {
    val outputs = mutableListOf<Output?>()
    var address = start + 1 + 2 * readByte(story, start)
    var farthestTarget = address
    var firstEnd = -1
    var outputsAtFirstEnd = 0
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
            return buildRoutine(start, end, outputs.take(outputsAtFirstEnd), isLast = true)
        }
        outputLabel(story, header, instruction)?.let { outputs += it }
        instruction.target?.let { farthestTarget = maxOf(farthestTarget, it) }
        address = instruction.next
        if (instruction.endsBlock) {
            outputs += null
            if (firstEnd < 0) {
                firstEnd = address
                outputsAtFirstEnd = outputs.size
            }
            if (address > farthestTarget && looksLikeRoutineStart(story, address, header)) {
                return buildRoutine(start, address, outputs, isLast = false)
            }
        }
    }
}

private fun outputLabel(story: ByteArray, header: StoryHeader, instruction: Instruction): Output? {
    val count = instruction.count
    val number = instruction.number
    return when {
        instruction.text != null -> Output("[${short(instruction.text)}]", instruction)
        count == OperandCount.OP0 && number == 11 -> Output("<a capo>", instruction)
        count == OperandCount.OP1 && number == 10 -> Output("<oggetto>", instruction)
        count == OperandCount.OP1 && number == 7 -> Output("<parola del giocatore>", instruction)
        // Una routine chiamata in mezzo a una frase spesso stampa a sua volta qualcosa.
        count == OperandCount.VAR && number == 0 -> Output("<routine>", instruction)
        count == OperandCount.VAR && number == 6 -> Output("<numero>", instruction)
        count == OperandCount.OP1 && number == 13 -> {
            val target = instruction.operands[0] * 2
            val isConstant = instruction.operandTypes[0] == LARGE_CONSTANT && target < header.fileLength
            if (isConstant) {
                val text = runCatching { decodeText(story, target, header.abbreviations).text }.getOrNull()
                if (text != null) Output("[${short(text)}]", instruction, target) else null
            } else {
                Output("<testo>", instruction)
            }
        }
        else -> null
    }
}

private fun short(text: String): String {
    val oneLine = text.replace("\n", "\\n")
    return if (oneLine.length <= LABEL_LENGTH) oneLine else oneLine.take(LABEL_LENGTH) + "..."
}

private fun buildRoutine(start: Int, end: Int, outputs: List<Output?>, isLast: Boolean): Routine {
    val strings = mutableListOf<StoryString>()
    val paddrContexts = mutableMapOf<Int, String>()
    for ((index, output) in outputs.withIndex()) {
        if (output == null) continue
        val context = contextAround(outputs, index)
        val instruction = output.instruction
        val text = instruction.text
        if (text != null) {
            val kind = if (instruction.number == 3) StringKind.PRINT_RET else StringKind.PRINT
            strings += StoryString(instruction.textAddress, kind, text, context = context)
        } else if (output.paddrTarget >= 0 && context.isNotEmpty()) {
            paddrContexts[output.paddrTarget] = context
        }
    }
    return Routine(start, end, strings, paddrContexts, isLast)
}

// Per esempio: [The ] + <oggetto> + {QUESTO} + <a capo>, dove {QUESTO} è il testo da tradurre.
private fun contextAround(outputs: List<Output?>, index: Int): String {
    val before = mutableListOf<String>()
    var i = index - 1
    while (i >= 0 && before.size < CONTEXT_NEIGHBOURS) {
        val output = outputs[i] ?: break
        before.add(0, output.label)
        i--
    }
    val after = mutableListOf<String>()
    i = index + 1
    while (i < outputs.size && after.size < CONTEXT_NEIGHBOURS) {
        val output = outputs[i] ?: break
        after += output.label
        i++
    }
    if (before.isEmpty() && after.isEmpty()) return ""
    return (before + "{QUESTO}" + after).joinToString(" + ")
}

// Dopo un return può esserci codice che nessuno raggiunge, lasciato dal compilatore di Infocom.
// Una routine nuova inizia a un indirizzo pari, dopo un byte di riempimento a zero, con al massimo 15 variabili.
private fun looksLikeRoutineStart(story: ByteArray, address: Int, header: StoryHeader): Boolean {
    if (address % 2 == 1 && readByte(story, address) != 0) return false
    val start = address + address % 2
    return start < header.fileLength && readByte(story, start) <= 15
}

private fun highStrings(story: ByteArray, header: StoryHeader, codeEnd: Int, contexts: Map<Int, String>): List<StoryString> {
    val strings = mutableListOf<StoryString>()
    var address = codeEnd + codeEnd % 2
    while (address < header.fileLength - 1) {
        val decoded = runCatching { decodeText(story, address, header.abbreviations) }.getOrNull() ?: break
        strings += StoryString(address, StringKind.HIGH, decoded.text, context = contexts[address] ?: "")
        address = decoded.nextAddress + decoded.nextAddress % 2
    }
    return strings
}
