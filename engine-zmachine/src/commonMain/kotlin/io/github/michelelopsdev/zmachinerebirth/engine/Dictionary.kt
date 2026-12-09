package io.github.michelelopsdev.zmachinerebirth.engine

// Divide la riga scritta dal giocatore in parole e le cerca nel dizionario (Standard 1.1, §13).
class Dictionary(private val memory: ByteArray, private val address: Int) {
    private val separators: Set<Char>
    private val entryLength: Int
    private val entryCount: Int
    private val entriesAddress: Int

    init {
        val separatorCount = readByte(memory, address)
        separators = (1..separatorCount).map { readByte(memory, address + it).toChar() }.toSet()
        entryLength = readByte(memory, address + 1 + separatorCount)
        entryCount = readWord(memory, address + 2 + separatorCount)
        entriesAddress = address + 4 + separatorCount
    }

    fun lookup(word: String): Int {
        val encoded = encodeDictionaryWord(word)
        for (index in 0 until entryCount) {
            val entry = entriesAddress + index * entryLength
            if ((0 until 4).all { memory[entry + it] == encoded[it] }) return entry
        }
        return 0
    }

    // Scrive nel buffer di analisi: numero di parole, poi per ognuna indirizzo nel dizionario, lunghezza e posizione.
    fun tokenize(text: String, parseBuffer: Int) {
        val words = splitWords(text)
        val maxWords = readByte(memory, parseBuffer)
        val count = minOf(words.size, maxWords)
        writeByte(memory, parseBuffer + 1, count)
        for (index in 0 until count) {
            val (word, position) = words[index]
            val entry = parseBuffer + 2 + index * 4
            writeWord(memory, entry, lookup(word))
            writeByte(memory, entry + 2, word.length)
            // La posizione conta dal byte 1 del buffer di testo, dove inizia il testo in v3.
            writeByte(memory, entry + 3, position + 1)
        }
    }

    // I separatori (come la virgola) sono parole a sé; lo spazio separa e basta.
    private fun splitWords(text: String): List<Pair<String, Int>> {
        val words = mutableListOf<Pair<String, Int>>()
        var start = -1
        for ((index, char) in text.withIndex()) {
            val isSeparator = char in separators
            if (char == ' ' || isSeparator) {
                if (start >= 0) words.add(text.substring(start, index) to start)
                start = -1
                if (isSeparator) words.add(char.toString() to index)
            } else if (start < 0) {
                start = index
            }
        }
        if (start >= 0) words.add(text.substring(start) to start)
        return words
    }
}
