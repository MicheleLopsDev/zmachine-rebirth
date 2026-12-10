package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.random.Random

enum class RunState {
    // Il gioco aspetta una riga dal giocatore: va passata con provideInput.
    WAITING_FOR_INPUT,
    FINISHED,
}

// Una chiamata di routine in corso: dove tornare, le variabili locali e dove salvare il risultato.
internal class CallFrame(
    val returnAddress: Int,
    val locals: IntArray,
    val storeVariable: Int?,
    val stackSize: Int,
)

// L'interprete della versione 3. Non usa thread: run() esegue istruzioni finché il gioco
// non chiede una riga o finisce, così la stessa classe va bene sia in console sia in un'app.
class ZMachine(private val originalStory: ByteArray) {
    internal var memory = originalStory.copyOf()
    internal val header = readStoryHeader(memory)
    internal val objects get() = ObjectTable(memory, header.objectTable, header.abbreviations)
    internal val dictionary get() = Dictionary(memory, header.dictionary)

    internal var pc = header.initialPc
    internal val stack = ArrayDeque<Int>()
    internal val frames = ArrayDeque<CallFrame>()
    internal var random: Random = Random.Default
    internal val output = StringBuilder()
    internal var finished = false
    internal var pendingRead: IntArray? = null
    internal var instructionStart = 0
    internal var readInstructionStart = 0

    // Chi usa la macchina decide dove tenere i salvataggi: restituisce true se il salvataggio è riuscito.
    // Senza questi due, i comandi "save" e "restore" del gioco rispondono che non è stato possibile.
    var onSave: ((ByteArray) -> Boolean)? = null
    var onRestore: (() -> ByteArray?)? = null

    // Senza traduzione si gioca in inglese, come nell'originale.
    var translation: Translation? = null

    // Con true i nomi degli oggetti nel testo sono marcati (ObjectMarks.kt), così l'interfaccia li evidenzia.
    // Spento all'inizio: la console e i tool vedono il testo pulito.
    var markObjectNames = false

    // La variabile in cui il parser del gioco tiene l'oggetto del comando ("apri cassetta" -> cassetta).
    // Serve alle desinenze delle risposte che non scrivono il nome: "È già apert{o|a|i|e}." (docs/35).
    var directObjectVariable: Int? = null

    init {
        require(header.version == 3) { "Per ora è supportata solo la versione 3, questo file è la ${header.version}" }
    }

    fun run(): RunState {
        while (!finished && pendingRead == null) {
            executeInstruction()
        }
        return if (finished) RunState.FINISHED else RunState.WAITING_FOR_INPUT
    }

    // Il testo prodotto dall'ultima chiamata a run().
    fun takeOutput(): String {
        var text = output.toString()
        output.clear()
        if (markObjectNames) text = markObjectWords(text, objectsInScope().map { wordsOf(it) })
        return text
    }

    fun provideInput(line: String) {
        val read = pendingRead ?: return
        pendingRead = null
        val textBuffer = read[0]
        val parseBuffer = read[1]
        // Il buffer dice quanti caratteri entrano; il gioco si aspetta tutto minuscolo.
        val maxLength = readByte(memory, textBuffer) - 1
        val command = translation?.commands?.toEnglish(line) ?: line
        val text = command.lowercase().take(maxLength)
        for ((index, char) in text.withIndex()) {
            writeByte(memory, textBuffer + 1 + index, char.code)
        }
        writeByte(memory, textBuffer + 1 + text.length, 0)
        dictionary.tokenize(text, parseBuffer)
    }

    // La stanza in cui si trova il giocatore (la variabile globale 0), per la mappa; 0 prima dell'inizio.
    fun currentRoom(): Int = readVariable(16)

    // Il nome della stanza come lo stampa il gioco, tradotto se c'è la traduzione.
    fun roomName(room: Int): String = objectName(room)

    // La riga di stato della v3: stanza attuale e punteggio, oppure l'ora nei giochi "a tempo".
    fun statusLine(): String {
        val location = readVariable(16)
        val room = if (location == 0) "" else objectName(location)
        val isTimeGame = (readByte(memory, 1) and 0x02) != 0
        val first = readVariable(17).toShort().toInt()
        val second = readVariable(18)
        val right = if (isTimeGame) "${first}:${second.toString().padStart(2, '0')}" else "Punti: $first  Mosse: $second"
        return "$room    $right"
    }

    // Il salvataggio automatico, possibile solo mentre il gioco aspetta un comando.
    // Punta all'istruzione di lettura: quando si riprende, il gioco torna ad aspettare lo stesso comando.
    // Per questo va riaperto solo con resume(), non con il comando "restore" del gioco.
    fun autosave(): ByteArray? {
        if (pendingRead == null) return null
        return writeQuetzal(originalStory, header, SavedState(readInstructionStart, memory, frames.toList(), stack.toList()))
    }

    // Riprende da un salvataggio automatico; dopo va chiamato run().
    fun resume(autosave: ByteArray): Boolean = loadState(autosave)

    internal fun saveForGame(): ByteArray =
        writeQuetzal(originalStory, header, SavedState(pc, memory, frames.toList(), stack.toList()))

    internal fun loadState(data: ByteArray): Boolean {
        val state = readQuetzal(data, originalStory, header) ?: return false
        memory = state.memory
        pc = state.pc
        stack.clear()
        stack.addAll(state.stack)
        frames.clear()
        frames.addAll(state.frames)
        pendingRead = null
        finished = false
        return true
    }

    internal fun restart() {
        memory = originalStory.copyOf()
        pc = header.initialPc
        stack.clear()
        frames.clear()
    }

    // Variabile 0: la cima dello stack; 1-15: le locali della routine; 16-255: le globali.
    internal fun readVariable(variable: Int): Int = when {
        variable == 0 -> stack.removeLast()
        variable < 16 -> frames.last().locals[variable - 1]
        else -> readWord(memory, header.globalVariables + (variable - 16) * 2)
    }

    internal fun writeVariable(variable: Int, value: Int) {
        val word = value and 0xFFFF
        when {
            variable == 0 -> stack.addLast(word)
            variable < 16 -> frames.last().locals[variable - 1] = word
            else -> writeWord(memory, header.globalVariables + (variable - 16) * 2, word)
        }
    }

    // Le istruzioni che ricevono il numero di una variabile (inc, dec, load, store, pull)
    // leggono e scrivono la cima dello stack senza aggiungere né togliere (§6.3.4).
    internal fun readVariableInPlace(variable: Int): Int =
        if (variable == 0) stack.last() else readVariable(variable)

    internal fun writeVariableInPlace(variable: Int, value: Int) {
        if (variable == 0) {
            stack.removeLast()
        }
        writeVariable(variable, value)
    }

    internal fun nextByte(): Int = readByte(memory, pc++)

    internal fun nextWord(): Int {
        val value = readWord(memory, pc)
        pc += 2
        return value
    }

    // Il genere dell'ultimo oggetto scritto nella frase, per le desinenze tra graffe (Endings.kt).
    private var sentenceGender: Gender? = null

    internal fun print(text: String) {
        output.append(text)
        if ('\n' in text) sentenceGender = null
    }

    // Ogni testo della storia passa da qui: se la traduzione ha il testo di quell'indirizzo, si usa quello.
    internal fun printText(address: Int, original: String) {
        val translated = translation?.texts?.get(address)
        print(if (translated != null) chooseEndings(translated, sentenceGender ?: directObjectGender()) else original)
    }

    // Il genere dell'oggetto del comando, se il gioco ne ha uno in quel momento.
    private fun directObjectGender(): Gender? {
        val variable = directObjectVariable ?: return null
        val objectNumber = readVariable(variable)
        if (objectNumber == 0) return null
        return translation?.genders?.get(objectNumber) ?: Gender.MALE
    }

    internal fun objectName(objectNumber: Int): String {
        val original = objects.name(objectNumber)
        return translation?.texts?.get(objects.nameAddress(objectNumber)) ?: original
    }

    internal fun printObjectName(objectNumber: Int) {
        val name = objectName(objectNumber)
        val translation = translation
        if (translation?.language == "it") {
            val gender = translation.genders[objectNumber] ?: Gender.MALE
            fixItalianArticle(output, name, gender)
        }
        if (markObjectNames && !isRoom(objectNumber)) {
            print(markedObject(name, wordsOf(objectNumber).wordForInput))
        } else {
            print(name)
        }
        sentenceGender = translation?.genders?.get(objectNumber) ?: Gender.MALE
    }

    // Gli oggetti nella stanza del giocatore, anche dentro altri oggetti (compreso quello che porta con sé).
    // Servono per riconoscerli nelle descrizioni, dove il nome non passa da print_obj.
    private fun objectsInScope(): List<Int> {
        val location = readVariable(16)
        if (location == 0) return emptyList()
        val found = mutableListOf<Int>()
        fun visit(parent: Int) {
            var child = objects.child(parent)
            while (child != 0) {
                found.add(child)
                visit(child)
                child = objects.sibling(child)
            }
        }
        visit(location)
        return found
    }

    // L'ultima parola del nome inglese è il sostantivo ("brown sack"): con la traduzione si cercano
    // le parole che il giocatore usa per dirlo ("sacco"), senza si usa quella inglese.
    // Nel campo va la parola che compare nel nome ("volantino", non "opuscolo"), o il nome stesso se il gioco
    // lo capisce ("botola"); altrimenti la parola più corta.
    // Se l'ultima parola non ha traduzioni ("cake frosted with red letters"), si prova la prima che ne ha ("cake").
    private fun wordsOf(objectNumber: Int): ObjectWords {
        val name = objectName(objectNumber)
        val englishWords = objects.name(objectNumber).lowercase().split(" ")
        val noun = englishWords.last()
        val commands = translation?.commands ?: return ObjectWords(name, listOf(noun), noun)
        val found = commands.wordsFor(noun).ifEmpty {
            englishWords.asSequence().map { commands.wordsFor(it) }.firstOrNull { it.isNotEmpty() }.orEmpty()
        }
        val words = found.sortedBy { it.length }
        val inName = words.firstOrNull { it in normalize(name).split(" ", "'") }
        val wordForInput = inName ?: normalize(name).takeIf { commands.knows(it) } ?: words.firstOrNull() ?: name
        return ObjectWords(name, words, wordForInput)
    }

    // Le stanze hanno tutte lo stesso genitore, quello della stanza in cui si trova il giocatore.
    private fun isRoom(objectNumber: Int): Boolean {
        val location = readVariable(16)
        return location != 0 && objects.parent(objectNumber) == objects.parent(location)
    }

    internal fun call(packedAddress: Int, arguments: List<Int>, storeVariable: Int?) {
        if (packedAddress == 0) {
            storeVariable?.let { writeVariable(it, 0) }
            return
        }
        // In v3 gli indirizzi delle routine sono divisi per 2.
        var address = packedAddress * 2
        val localCount = readByte(memory, address++)
        val locals = IntArray(localCount) { readWord(memory, address + it * 2) }
        address += localCount * 2
        for (index in 0 until minOf(arguments.size, localCount)) {
            locals[index] = arguments[index]
        }
        frames.addLast(CallFrame(pc, locals, storeVariable, stack.size))
        pc = address
    }

    internal fun returnFromRoutine(value: Int) {
        val frame = frames.removeLast()
        while (stack.size > frame.stackSize) stack.removeLast()
        pc = frame.returnAddress
        frame.storeVariable?.let { writeVariable(it, value) }
    }

    // Dopo ogni istruzione di confronto c'è un salto: 1 o 2 byte che dicono dove andare se la condizione vale (§4.7).
    internal fun branch(condition: Boolean) {
        val first = nextByte()
        val jumpWhenTrue = (first and 0x80) != 0
        val offset = if ((first and 0x40) != 0) {
            first and 0x3F
        } else {
            val raw = ((first and 0x3F) shl 8) or nextByte()
            // I 14 bit hanno il segno: sopra 0x1FFF il salto è all'indietro.
            if ((raw and 0x2000) != 0) raw - 0x4000 else raw
        }
        if (condition != jumpWhenTrue) return
        when (offset) {
            0 -> returnFromRoutine(0)
            1 -> returnFromRoutine(1)
            else -> pc += offset - 2
        }
    }

    internal fun storeResult(value: Int) {
        writeVariable(nextByte(), value)
    }

    // Il primo byte dice la forma dell'istruzione e quindi come leggere operandi e codice (§4.3).
    private fun executeInstruction() {
        instructionStart = pc
        val opcode = nextByte()
        when {
            opcode == 0xBE -> error("Istruzioni estese non presenti nella versione 3")
            (opcode and 0xC0) == 0xC0 -> {
                val operands = readVariableOperands()
                if ((opcode and 0x20) == 0) execute2Op(opcode and 0x1F, operands) else executeVar(opcode and 0x1F, operands)
            }
            (opcode and 0xC0) == 0x80 -> {
                val type = (opcode shr 4) and 0x03
                if (type == 3) {
                    execute0Op(opcode and 0x0F)
                } else {
                    execute1Op(opcode and 0x0F, readOperand(type))
                }
            }
            else -> {
                val first = readOperand(if ((opcode and 0x40) != 0) 2 else 1)
                val second = readOperand(if ((opcode and 0x20) != 0) 2 else 1)
                execute2Op(opcode and 0x1F, listOf(first, second))
            }
        }
    }

    // Tipo 0: costante da 2 byte; 1: costante da 1 byte; 2: variabile; 3: assente.
    private fun readOperand(type: Int): Int = when (type) {
        0 -> nextWord()
        1 -> nextByte()
        else -> readVariable(nextByte())
    }

    private fun readVariableOperands(): List<Int> {
        val types = nextByte()
        val operands = mutableListOf<Int>()
        for (shift in listOf(6, 4, 2, 0)) {
            val type = (types shr shift) and 0x03
            if (type == 3) break
            operands.add(readOperand(type))
        }
        return operands
    }
}
