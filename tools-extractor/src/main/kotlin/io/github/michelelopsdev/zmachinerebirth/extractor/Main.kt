package io.github.michelelopsdev.zmachinerebirth.extractor

import io.github.michelelopsdev.zmachinerebirth.contentpack.ImportResult
import io.github.michelelopsdev.zmachinerebirth.contentpack.RejectReason
import io.github.michelelopsdev.zmachinerebirth.contentpack.importGame
import io.github.michelelopsdev.zmachinerebirth.engine.StoryHeader
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("Uso: tools-extractor <zip del gioco o file della storia>")
        exitProcess(1)
    }
    val file = File(args[0])
    if (!file.isFile) {
        println("File non trovato: ${file.absolutePath}")
        exitProcess(1)
    }

    when (val result = importGame(file.readBytes())) {
        is ImportResult.Valid -> {
            println("Valido: ${result.game.title}")
            printHeader(result.header)
        }
        is ImportResult.Rejected -> {
            println("Rifiutato: ${rejectMessage(result.reason)}")
            exitProcess(1)
        }
    }
}

private fun printHeader(header: StoryHeader) {
    println("  versione        ${header.version}")
    println("  release         ${header.release}")
    println("  serial          ${header.serial}")
    println("  checksum        ${hex(header.checksum)}")
    println("  lunghezza       ${header.fileLength} byte")
    println("  memoria alta    ${hex(header.highMemory)}")
    println("  PC iniziale     ${hex(header.initialPc)}")
    println("  dizionario      ${hex(header.dictionary)}")
    println("  oggetti         ${hex(header.objectTable)}")
    println("  variabili       ${hex(header.globalVariables)}")
    println("  memoria statica ${hex(header.staticMemory)}")
    println("  abbreviazioni   ${hex(header.abbreviations)}")
}

private fun hex(value: Int): String = "%04x".format(value)

private fun rejectMessage(reason: RejectReason): String = when (reason) {
    RejectReason.UNKNOWN_ARCHIVE -> "questo archivio non è una versione supportata (vedi docs/09-giochi-supportati.md)"
    RejectReason.MISSING_STORY -> "nell'archivio manca il file della storia"
    RejectReason.UNKNOWN_STORY -> "il file della storia non è una versione supportata"
    RejectReason.HEADER_MISMATCH -> "l'header del file della storia non corrisponde alla versione supportata"
}
