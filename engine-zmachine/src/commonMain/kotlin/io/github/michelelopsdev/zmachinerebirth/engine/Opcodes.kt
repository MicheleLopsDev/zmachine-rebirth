package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.random.Random

// L'esecuzione delle istruzioni della versione 3, divise per numero di operandi (Standard 1.1, §14).
// I numeri della Z-Machine sono a 16 bit: toSigned li riporta tra -32768 e 32767 per i confronti e i calcoli.

private fun toSigned(value: Int): Int = value.toShort().toInt()

internal fun ZMachine.execute2Op(opcode: Int, operands: List<Int>) {
    val a = operands[0]
    val b = operands.getOrElse(1) { 0 }
    when (opcode) {
        0x01 -> branch(operands.drop(1).any { it == a })
        0x02 -> branch(toSigned(a) < toSigned(b))
        0x03 -> branch(toSigned(a) > toSigned(b))
        0x04 -> {
            val value = toSigned(readVariableInPlace(a)) - 1
            writeVariableInPlace(a, value)
            branch(value < toSigned(b))
        }
        0x05 -> {
            val value = toSigned(readVariableInPlace(a)) + 1
            writeVariableInPlace(a, value)
            branch(value > toSigned(b))
        }
        0x06 -> branch(objects.parent(a) == b)
        0x07 -> branch((a and b) == b)
        0x08 -> storeResult(a or b)
        0x09 -> storeResult(a and b)
        0x0A -> branch(objects.hasAttribute(a, b))
        0x0B -> objects.setAttribute(a, b, true)
        0x0C -> objects.setAttribute(a, b, false)
        0x0D -> writeVariableInPlace(a, b)
        0x0E -> objects.insert(a, b)
        0x0F -> storeResult(readWord(memory, (a + 2 * toSigned(b)) and 0xFFFF))
        0x10 -> storeResult(readByte(memory, (a + toSigned(b)) and 0xFFFF))
        0x11 -> storeResult(objects.property(a, b))
        0x12 -> storeResult(objects.propertyDataAddress(a, b))
        0x13 -> storeResult(objects.nextProperty(a, b))
        0x14 -> storeResult(toSigned(a) + toSigned(b))
        0x15 -> storeResult(toSigned(a) - toSigned(b))
        0x16 -> storeResult(toSigned(a) * toSigned(b))
        0x17 -> storeResult(toSigned(a) / divisor(b))
        0x18 -> storeResult(toSigned(a) % divisor(b))
        else -> error("Istruzione 2OP sconosciuta: $opcode")
    }
}

private fun divisor(value: Int): Int {
    check(value != 0) { "Divisione per zero" }
    return toSigned(value)
}

internal fun ZMachine.execute1Op(opcode: Int, a: Int) {
    when (opcode) {
        0x00 -> branch(a == 0)
        0x01 -> objects.sibling(a).let { storeResult(it); branch(it != 0) }
        0x02 -> objects.child(a).let { storeResult(it); branch(it != 0) }
        0x03 -> storeResult(objects.parent(a))
        0x04 -> storeResult(objects.propertyLength(a))
        0x05 -> writeVariableInPlace(a, toSigned(readVariableInPlace(a)) + 1)
        0x06 -> writeVariableInPlace(a, toSigned(readVariableInPlace(a)) - 1)
        0x07 -> printText(a, decodeText(memory, a, header.abbreviations).text)
        0x09 -> objects.remove(a)
        0x0A -> printObjectName(a)
        0x0B -> returnFromRoutine(a)
        0x0C -> pc += toSigned(a) - 2
        0x0D -> printText(a * 2, decodeText(memory, a * 2, header.abbreviations).text)
        0x0E -> storeResult(readVariableInPlace(a))
        0x0F -> storeResult(a.inv())
        else -> error("Istruzione 1OP sconosciuta: $opcode")
    }
}

internal fun ZMachine.execute0Op(opcode: Int) {
    when (opcode) {
        0x00 -> returnFromRoutine(1)
        0x01 -> returnFromRoutine(0)
        0x02 -> printInlineText()
        0x03 -> { printInlineText(); print("\n"); returnFromRoutine(1) }
        0x04 -> Unit
        // In v3 save e restore sono seguiti da un salto: il gioco lo usa per dire "Ok." o "Failed."
        // Il salvataggio ricorda il punto del salto; dopo un restore si riparte da lì, come se il save fosse appena riuscito.
        0x05 -> branch(onSave?.invoke(saveForGame()) ?: false)
        0x06 -> {
            val data = onRestore?.invoke()
            branch(data != null && loadState(data))
        }
        0x07 -> restart()
        0x08 -> returnFromRoutine(stack.removeLast())
        0x09 -> stack.removeLast()
        0x0A -> finished = true
        0x0B -> print("\n")
        0x0C -> Unit
        0x0D -> branch(calculateChecksum(memory, header.fileLength) == header.checksum)
        else -> error("Istruzione 0OP sconosciuta: $opcode")
    }
}

private fun ZMachine.printInlineText() {
    val address = pc
    val decoded = decodeText(memory, address, header.abbreviations)
    pc = decoded.nextAddress
    printText(address, decoded.text)
}

internal fun ZMachine.executeVar(opcode: Int, operands: List<Int>) {
    when (opcode) {
        0x00 -> call(operands[0], operands.drop(1), nextByte())
        0x01 -> writeWord(memory, (operands[0] + 2 * toSigned(operands[1])) and 0xFFFF, operands[2])
        0x02 -> writeByte(memory, (operands[0] + toSigned(operands[1])) and 0xFFFF, operands[2])
        0x03 -> objects.setProperty(operands[0], operands[1], operands[2])
        // Il gioco si ferma qui: la riga arriva con provideInput e run() riparte dall'istruzione dopo.
        0x04 -> {
            pendingRead = intArrayOf(operands[0], operands[1])
            readInstructionStart = instructionStart
        }
        0x05 -> print(zsciiToChar(operands[0]).toString())
        0x06 -> print(toSigned(operands[0]).toString())
        0x07 -> storeResult(randomNumber(toSigned(operands[0])))
        0x08 -> stack.addLast(operands[0])
        0x09 -> {
            val value = stack.removeLast()
            writeVariableInPlace(operands[0], value)
        }
        // Finestre, flussi di output e suoni: Zork I non ne ha bisogno, per ora si ignorano.
        0x0A, 0x0B, 0x13, 0x14, 0x15 -> Unit
        else -> error("Istruzione VAR sconosciuta: $opcode")
    }
}

// Con un numero positivo restituisce un valore da 1 a quel numero; con zero o negativo cambia il seme (§2.4).
private fun ZMachine.randomNumber(range: Int): Int {
    if (range > 0) return random.nextInt(1, range + 1)
    random = if (range == 0) Random.Default else Random(range)
    return 0
}
