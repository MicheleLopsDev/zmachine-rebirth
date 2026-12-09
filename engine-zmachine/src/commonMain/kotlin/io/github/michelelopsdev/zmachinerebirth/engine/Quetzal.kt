package io.github.michelelopsdev.zmachinerebirth.engine

// Il formato standard dei salvataggi Z-Machine (Quetzal 1.4): un file IFF "FORM IFZS" con tre blocchi.
// IFhd identifica il gioco, CMem contiene la memoria cambiata rispetto all'originale, Stks lo stack delle chiamate.
// Essendo standard, un salvataggio si può aprire anche con altri interpreti come Frotz.

internal class SavedState(val pc: Int, val memory: ByteArray, val frames: List<CallFrame>, val stack: List<Int>)

internal fun writeQuetzal(originalStory: ByteArray, header: StoryHeader, state: SavedState): ByteArray {
    val output = ByteBuilder()
    output.chunk("IFhd") {
        writeWord(header.release)
        writeBytes(header.serial.encodeToByteArray())
        writeWord(header.checksum)
        writeByte(state.pc shr 16)
        writeWord(state.pc and 0xFFFF)
    }
    output.chunk("CMem") { writeBytes(compressMemory(originalStory, state.memory, header.staticMemory)) }
    output.chunk("Stks") { writeStacks(state) }

    val form = ByteBuilder()
    form.writeBytes("FORM".encodeToByteArray())
    form.writeInt(output.size + 4)
    form.writeBytes("IFZS".encodeToByteArray())
    form.writeBytes(output.toByteArray())
    return form.toByteArray()
}

// Restituisce null se il file non è un salvataggio valido di questa stessa versione del gioco.
internal fun readQuetzal(data: ByteArray, originalStory: ByteArray, header: StoryHeader): SavedState? {
    if (data.size < 12 || data.decodeToString(0, 4) != "FORM" || data.decodeToString(8, 12) != "IFZS") return null
    var pc = -1
    var memory: ByteArray? = null
    var frames: List<CallFrame> = emptyList()
    var stack: List<Int> = emptyList()

    var position = 12
    while (position + 8 <= data.size) {
        val id = data.decodeToString(position, position + 4)
        val length = readInt(data, position + 4)
        val start = position + 8
        if (start + length > data.size) return null
        val body = data.copyOfRange(start, start + length)
        when (id) {
            "IFhd" -> {
                val sameGame = readWord(body, 0) == header.release &&
                    body.decodeToString(2, 8) == header.serial &&
                    readWord(body, 8) == header.checksum
                if (!sameGame) return null
                pc = (readByte(body, 10) shl 16) or readWord(body, 11)
            }
            "CMem" -> memory = decompressMemory(originalStory, body, header.staticMemory)
            "UMem" -> memory = originalStory.copyOf().also { body.copyInto(it, 0, 0, minOf(body.size, header.staticMemory)) }
            "Stks" -> {
                val parsed = readStacks(body)
                frames = parsed.first
                stack = parsed.second
            }
        }
        // I blocchi IFF di lunghezza dispari hanno un byte di riempimento.
        position = start + length + (length % 2)
    }
    if (pc < 0 || memory == null) return null
    return SavedState(pc, memory, frames, stack)
}

// Si salvano solo le differenze con il file originale: XOR byte per byte, e le sequenze di zeri
// (byte uguali) si scrivono come uno zero seguito da quanti altri zeri ci sono, fino a 256.
private fun compressMemory(originalStory: ByteArray, memory: ByteArray, dynamicSize: Int): ByteArray {
    val output = ByteBuilder()
    var zeros = 0
    for (address in 0 until dynamicSize) {
        val difference = (memory[address].toInt() xor originalStory[address].toInt()) and 0xFF
        if (difference == 0) {
            zeros++
            if (zeros == 256) {
                output.writeByte(0)
                output.writeByte(255)
                zeros = 0
            }
        } else {
            if (zeros > 0) {
                output.writeByte(0)
                output.writeByte(zeros - 1)
                zeros = 0
            }
            output.writeByte(difference)
        }
    }
    // Gli zeri finali si possono omettere: chi legge considera invariato il resto della memoria.
    return output.toByteArray()
}

private fun decompressMemory(originalStory: ByteArray, compressed: ByteArray, dynamicSize: Int): ByteArray {
    val memory = originalStory.copyOf()
    var address = 0
    var index = 0
    while (index < compressed.size && address < dynamicSize) {
        val value = readByte(compressed, index++)
        if (value == 0) {
            address += 1 + readByte(compressed, index++)
        } else {
            memory[address] = (memory[address].toInt() xor value).toByte()
            address++
        }
    }
    return memory
}

// Ogni chiamata: indirizzo di ritorno (3 byte), opzioni, variabile del risultato, argomenti,
// numero di valori sullo stack, poi le variabili locali e i valori dello stack di quella chiamata.
// La prima voce è la routine principale, che non ha variabili locali.
private fun ByteBuilder.writeStacks(state: SavedState) {
    val boundaries = state.frames.map { it.stackSize } + state.stack.size
    writeFrame(returnAddress = 0, locals = IntArray(0), storeVariable = null, values = state.stack.subList(0, boundaries[0]))
    for ((index, frame) in state.frames.withIndex()) {
        val values = state.stack.subList(boundaries[index], boundaries[index + 1])
        writeFrame(frame.returnAddress, frame.locals, frame.storeVariable, values)
    }
}

private fun ByteBuilder.writeFrame(returnAddress: Int, locals: IntArray, storeVariable: Int?, values: List<Int>) {
    writeByte(returnAddress shr 16)
    writeWord(returnAddress and 0xFFFF)
    // Il bit 4 indica che il risultato della routine non va salvato da nessuna parte.
    writeByte(locals.size or (if (storeVariable == null) 0x10 else 0))
    writeByte(storeVariable ?: 0)
    writeByte(0)
    writeWord(values.size)
    for (local in locals) writeWord(local)
    for (value in values) writeWord(value)
}

private fun readStacks(body: ByteArray): Pair<List<CallFrame>, List<Int>> {
    val frames = mutableListOf<CallFrame>()
    val stack = mutableListOf<Int>()
    var position = 0
    var isMainRoutine = true
    while (position + 8 <= body.size) {
        val returnAddress = (readByte(body, position) shl 16) or readWord(body, position + 1)
        val flags = readByte(body, position + 3)
        val storeVariable = if ((flags and 0x10) != 0) null else readByte(body, position + 4)
        val localCount = flags and 0x0F
        val valueCount = readWord(body, position + 6)
        position += 8
        val locals = IntArray(localCount) { readWord(body, position + it * 2) }
        position += localCount * 2
        if (!isMainRoutine) {
            frames.add(CallFrame(returnAddress, locals, storeVariable, stack.size))
        }
        repeat(valueCount) {
            stack.add(readWord(body, position))
            position += 2
        }
        isMainRoutine = false
    }
    return frames to stack
}

private fun readInt(data: ByteArray, address: Int): Int = (readWord(data, address) shl 16) or readWord(data, address + 2)

// Un piccolo aiuto per scrivere byte in sequenza.
private class ByteBuilder {
    private val bytes = mutableListOf<Byte>()
    val size get() = bytes.size

    fun writeByte(value: Int) {
        bytes.add(value.toByte())
    }

    fun writeWord(value: Int) {
        writeByte(value shr 8)
        writeByte(value)
    }

    fun writeInt(value: Int) {
        writeWord(value shr 16)
        writeWord(value and 0xFFFF)
    }

    fun writeBytes(values: ByteArray) {
        for (value in values) bytes.add(value)
    }

    fun chunk(id: String, writeBody: ByteBuilder.() -> Unit) {
        val body = ByteBuilder()
        body.writeBody()
        writeBytes(id.encodeToByteArray())
        writeInt(body.size)
        writeBytes(body.toByteArray())
        if (body.size % 2 == 1) writeByte(0)
    }

    fun toByteArray() = bytes.toByteArray()
}
