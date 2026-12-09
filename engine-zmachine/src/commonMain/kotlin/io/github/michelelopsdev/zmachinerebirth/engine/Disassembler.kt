package io.github.michelelopsdev.zmachinerebirth.engine

// Un disassemblatore minimo della versione 3: legge le istruzioni senza eseguirle,
// quanto basta per trovare i testi stampati dal codice (Standard 1.1, §4).
enum class OperandCount { OP0, OP1, OP2, VAR }

const val LARGE_CONSTANT = 0
const val SMALL_CONSTANT = 1
const val VARIABLE = 2

class Instruction(
    val address: Int,
    val count: OperandCount,
    val number: Int,
    val operands: List<Int>,
    val operandTypes: List<Int>,
    // Dove salta l'istruzione, se è un salto o un ramo verso un'altra istruzione.
    val target: Int?,
    // Il testo scritto subito dopo print e print_ret, con il suo indirizzo.
    val textAddress: Int,
    val text: String?,
    val next: Int,
) {
    // Dopo queste istruzioni il codice non prosegue alla riga successiva: return, print_ret, jump.
    val endsBlock: Boolean
        get() = (count == OperandCount.OP0 && number in setOf(0, 1, 3, 8)) ||
            (count == OperandCount.OP1 && number in setOf(11, 12))
}

fun decodeInstruction(story: ByteArray, address: Int, abbreviations: Int): Instruction {
    var current = address
    val opcode = readByte(story, current++)
    val types = mutableListOf<Int>()
    val count: OperandCount
    val number: Int
    when {
        opcode < 0x80 -> {
            // Forma lunga: due operandi, il bit a 1 vuol dire variabile, a 0 costante piccola.
            types += if ((opcode and 0x40) != 0) VARIABLE else SMALL_CONSTANT
            types += if ((opcode and 0x20) != 0) VARIABLE else SMALL_CONSTANT
            count = OperandCount.OP2
            number = opcode and 0x1F
        }
        opcode < 0xC0 -> {
            val type = (opcode shr 4) and 3
            if (type == 3) {
                count = OperandCount.OP0
            } else {
                types += type
                count = OperandCount.OP1
            }
            number = opcode and 0x0F
        }
        else -> {
            val typeByte = readByte(story, current++)
            for (shift in listOf(6, 4, 2, 0)) {
                val type = (typeByte shr shift) and 3
                if (type == 3) break
                types += type
            }
            count = if (opcode < 0xE0) OperandCount.OP2 else OperandCount.VAR
            number = opcode and 0x1F
        }
    }

    val operands = mutableListOf<Int>()
    for (type in types) {
        if (type == LARGE_CONSTANT) {
            operands += readWord(story, current)
            current += 2
        } else {
            operands += readByte(story, current++)
        }
    }

    if (storesResult(count, number)) current++

    var target: Int? = null
    if (hasBranch(count, number)) {
        val first = readByte(story, current++)
        var offset: Int
        if ((first and 0x40) != 0) {
            offset = first and 0x3F
        } else {
            offset = ((first and 0x3F) shl 8) or readByte(story, current++)
            if ((offset and 0x2000) != 0) offset -= 0x4000
        }
        // Gli offset 0 e 1 non sono salti: vogliono dire "return false" e "return true".
        if (offset > 1) target = current + offset - 2
    }
    if (count == OperandCount.OP1 && number == 12) {
        val offset = operands[0].toShort().toInt()
        target = current + offset - 2
    }

    var text: String? = null
    val textAddress = current
    if (count == OperandCount.OP0 && (number == 2 || number == 3)) {
        val decoded = decodeText(story, current, abbreviations)
        text = decoded.text
        current = decoded.nextAddress
    }
    return Instruction(address, count, number, operands, types, target, textAddress, text, current)
}

// Le tabelle delle istruzioni della versione 3 che salvano un risultato o hanno un ramo (§14).
private fun storesResult(count: OperandCount, number: Int): Boolean = when (count) {
    OperandCount.OP2 -> number in setOf(8, 9, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24)
    OperandCount.OP1 -> number in setOf(1, 2, 3, 4, 14, 15)
    OperandCount.OP0 -> false
    OperandCount.VAR -> number == 0 || number == 7
}

private fun hasBranch(count: OperandCount, number: Int): Boolean = when (count) {
    OperandCount.OP2 -> number in setOf(1, 2, 3, 4, 5, 6, 7, 10)
    OperandCount.OP1 -> number in setOf(0, 1, 2)
    OperandCount.OP0 -> number in setOf(5, 6, 13)
    OperandCount.VAR -> false
}
