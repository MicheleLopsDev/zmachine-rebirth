package io.github.michelelopsdev.zmachinerebirth.engine

// Il testo Z-Machine: tre caratteri da 5 bit in ogni parola da 2 byte (Standard 1.1, §3).
private const val ALPHABET_LOWER = "abcdefghijklmnopqrstuvwxyz"
private const val ALPHABET_UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

// In A2 il primo carattere (6) è l'inizio di un carattere ZSCII a 10 bit e il secondo (7) è "a capo".
private const val ALPHABET_PUNCTUATION = " \n0123456789.,!?_#'\"/\\-:()"

class DecodedText(val text: String, val nextAddress: Int)

fun decodeText(story: ByteArray, address: Int, abbreviationsTable: Int): DecodedText {
    val zChars = mutableListOf<Int>()
    var current = address
    while (true) {
        val word = readWord(story, current)
        current += 2
        zChars.add((word shr 10) and 0x1F)
        zChars.add((word shr 5) and 0x1F)
        zChars.add(word and 0x1F)
        // Il bit più alto della parola segna la fine del testo.
        if ((word and 0x8000) != 0) break
    }
    return DecodedText(zCharsToText(story, zChars, abbreviationsTable), current)
}

private fun zCharsToText(story: ByteArray, zChars: List<Int>, abbreviationsTable: Int): String {
    val text = StringBuilder()
    var alphabet = 0
    var index = 0
    while (index < zChars.size) {
        val zChar = zChars[index]
        when {
            zChar == 0 -> text.append(' ')
            zChar in 1..3 -> {
                // Abbreviazione: il carattere dopo dice quale delle 96 parole frequenti inserire (§3.3).
                if (index + 1 < zChars.size && abbreviationsTable != 0) {
                    val entry = 32 * (zChar - 1) + zChars[index + 1]
                    val wordAddress = readWord(story, abbreviationsTable + entry * 2) * 2
                    text.append(decodeText(story, wordAddress, 0).text)
                }
                index++
            }
            // In v3 4 e 5 cambiano alfabeto solo per il carattere successivo.
            zChar == 4 -> { alphabet = 1; index++; continue }
            zChar == 5 -> { alphabet = 2; index++; continue }
            alphabet == 2 && zChar == 6 -> {
                if (index + 2 < zChars.size) {
                    text.append(zsciiToChar((zChars[index + 1] shl 5) or zChars[index + 2]))
                }
                index += 2
            }
            alphabet == 0 -> text.append(ALPHABET_LOWER[zChar - 6])
            alphabet == 1 -> text.append(ALPHABET_UPPER[zChar - 6])
            else -> text.append(ALPHABET_PUNCTUATION[zChar - 6])
        }
        alphabet = 0
        index++
    }
    return text.toString()
}

fun zsciiToChar(zscii: Int): Char = if (zscii == 13) '\n' else zscii.toChar()

// Le parole del dizionario v3 sono i primi 6 caratteri Z, codificati in 4 byte (§13.3).
fun encodeDictionaryWord(word: String): ByteArray {
    val zChars = mutableListOf<Int>()
    for (char in word) {
        val lowerIndex = ALPHABET_LOWER.indexOf(char)
        val punctuationIndex = ALPHABET_PUNCTUATION.indexOf(char, startIndex = 2)
        when {
            lowerIndex >= 0 -> zChars.add(lowerIndex + 6)
            punctuationIndex >= 0 -> { zChars.add(5); zChars.add(punctuationIndex + 6) }
            else -> { zChars.add(5); zChars.add(6); zChars.add(char.code shr 5); zChars.add(char.code and 0x1F) }
        }
    }
    while (zChars.size < 6) zChars.add(5)
    val first = (zChars[0] shl 10) or (zChars[1] shl 5) or zChars[2]
    val second = (zChars[3] shl 10) or (zChars[4] shl 5) or zChars[5] or 0x8000
    return byteArrayOf((first shr 8).toByte(), first.toByte(), (second shr 8).toByte(), second.toByte())
}
