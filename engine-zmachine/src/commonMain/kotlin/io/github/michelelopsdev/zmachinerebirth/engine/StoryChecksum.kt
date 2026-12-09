package io.github.michelelopsdev.zmachinerebirth.engine

// Somma di tutti i byte dopo l'header, tenendo solo gli ultimi 16 bit (§11.1.6).
// Si usa la lunghezza dichiarata nell'header e non quella del file: Zork I r88, per esempio,
// è lungo 92.160 byte ma ne dichiara 84.876, e i byte in più sono solo riempimento.
fun calculateChecksum(story: ByteArray, declaredLength: Int): Int {
    val end = minOf(declaredLength, story.size)
    var sum = 0
    for (address in HEADER_SIZE until end) {
        sum += readByte(story, address)
    }
    return sum and 0xFFFF
}
