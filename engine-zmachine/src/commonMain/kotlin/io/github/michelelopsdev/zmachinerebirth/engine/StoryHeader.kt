package io.github.michelelopsdev.zmachinerebirth.engine

// I primi 64 byte di ogni file della storia: Standard 1.1, §11.
const val HEADER_SIZE = 64

data class StoryHeader(
    val version: Int,
    val release: Int,
    val highMemory: Int,
    val initialPc: Int,
    val dictionary: Int,
    val objectTable: Int,
    val globalVariables: Int,
    val staticMemory: Int,
    val serial: String,
    val abbreviations: Int,
    val fileLength: Int,
    val checksum: Int,
)

fun readStoryHeader(story: ByteArray): StoryHeader {
    require(story.size >= HEADER_SIZE) { "Il file è troppo corto per essere una storia Z-Machine: ${story.size} byte" }
    val version = readByte(story, 0x00)
    return StoryHeader(
        version = version,
        release = readWord(story, 0x02),
        highMemory = readWord(story, 0x04),
        initialPc = readWord(story, 0x06),
        dictionary = readWord(story, 0x08),
        objectTable = readWord(story, 0x0A),
        globalVariables = readWord(story, 0x0C),
        staticMemory = readWord(story, 0x0E),
        serial = story.decodeToString(0x12, 0x18),
        abbreviations = readWord(story, 0x18),
        fileLength = readWord(story, 0x1A) * fileLengthMultiplier(version),
        checksum = readWord(story, 0x1C),
    )
}

// L'header non contiene la lunghezza in byte ma divisa per un fattore che dipende dalla versione (§11.1.6).
private fun fileLengthMultiplier(version: Int): Int = when (version) {
    in 1..3 -> 2
    in 4..5 -> 4
    else -> 8
}

// In Kotlin il tipo Byte ha il segno: senza "and 0xFF" i valori da 128 a 255 diventerebbero negativi.
fun readByte(story: ByteArray, address: Int): Int = story[address].toInt() and 0xFF

// Nella Z-Machine i numeri da 2 byte hanno prima il byte più significativo (big-endian).
fun readWord(story: ByteArray, address: Int): Int = (readByte(story, address) shl 8) or readByte(story, address + 1)

fun writeByte(story: ByteArray, address: Int, value: Int) {
    story[address] = value.toByte()
}

fun writeWord(story: ByteArray, address: Int, value: Int) {
    story[address] = (value shr 8).toByte()
    story[address + 1] = value.toByte()
}
