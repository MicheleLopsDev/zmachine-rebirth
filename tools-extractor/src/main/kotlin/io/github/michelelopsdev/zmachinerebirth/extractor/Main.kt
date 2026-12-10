package io.github.michelelopsdev.zmachinerebirth.extractor

import io.github.michelelopsdev.zmachinerebirth.contentpack.loadSupportedGames
import io.github.michelelopsdev.zmachinerebirth.contentpack.AvailablePack
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.PACK_INFO_FILE
import io.github.michelelopsdev.zmachinerebirth.contentpack.TranslationIndex
import io.github.michelelopsdev.zmachinerebirth.contentpack.parsePackInfo
import io.github.michelelopsdev.zmachinerebirth.contentpack.parseTranslationIndex
import io.github.michelelopsdev.zmachinerebirth.contentpack.readTranslationPackage
import io.github.michelelopsdev.zmachinerebirth.contentpack.readZipEntry
import io.github.michelelopsdev.zmachinerebirth.contentpack.sha256Hex
import io.github.michelelopsdev.zmachinerebirth.contentpack.translationIndexToJson
import io.github.michelelopsdev.zmachinerebirth.contentpack.ImportResult
import io.github.michelelopsdev.zmachinerebirth.contentpack.RejectReason
import io.github.michelelopsdev.zmachinerebirth.contentpack.buildCatalog
import io.github.michelelopsdev.zmachinerebirth.contentpack.catalogFromJson
import io.github.michelelopsdev.zmachinerebirth.contentpack.catalogToJson
import io.github.michelelopsdev.zmachinerebirth.contentpack.importGame
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameHelp
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadGameHelp
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadTranslation
import io.github.michelelopsdev.zmachinerebirth.contentpack.matchesGame
import io.github.michelelopsdev.zmachinerebirth.engine.RunState
import io.github.michelelopsdev.zmachinerebirth.engine.StoryHeader
import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine
import io.github.michelelopsdev.zmachinerebirth.engine.extractStrings
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    when {
        args.size == 1 -> checkGame(args[0])
        args.size == 3 && args[1] == "--install" -> {
            val result = checkGame(args[0])
            val library = GameLibrary(args[2])
            library.install(result)
            printLibrary(library)
        }
        args.size == 2 && args[0] == "--list" -> printLibrary(GameLibrary(args[1]))
        args.size == 2 && args[0] == "--play" -> play(checkGame(args[1]), null)
        args.size == 3 && args[0] == "--play" -> play(checkGame(args[1]), File(args[2]))
        args.size == 3 && args[0] == "--strings" -> exportStrings(checkGame(args[1]), File(args[2]))
        args.size == 3 && args[0] == "--export-csv" -> exportSheet(File(args[1]), File(args[2]))
        args.size == 5 && args[0] == "--import-csv" -> importSheet(File(args[1]), File(args[2]), args[3], File(args[4]))
        args.size == 5 && args[0] == "--index" -> addToIndex(File(args[1]), File(args[2]), args[3], args[4])
        args.size == 6 && args[0] == "--pack" -> pack(File(args[1]), args[2], args[3], args[4], File(args[5]))
        args.size == 2 && args[0] == "--sounds" -> makeSounds(File(args[1]))
        else -> {
            println("Uso:")
            println("  tools-extractor <zip o file della storia>                 verifica il gioco")
            println("  tools-extractor <zip o file della storia> --install <cartella>  verifica e installa")
            println("  tools-extractor --sounds <cartella>                       genera i suoni dell'app")
            println("  tools-extractor --list <cartella>                         mostra la libreria")
            println("  tools-extractor --play <zip o file della storia> [strings_xx.json]  gioca in console, anche tradotto")
            println("  tools-extractor --strings <zip o file della storia> <file .json>  estrae i testi inglesi")
            println("  tools-extractor --export-csv <strings_en.json> <foglio.csv>     crea il foglio di traduzione")
            println("  tools-extractor --import-csv <strings_en.json> <foglio.csv> <lingua> <strings_xx.json>")
            println("                                                            rilegge il foglio tradotto")
            println("  tools-extractor --pack <strings_xx.json> <versione> <autori> <email> <pacchetto.zip>")
            println("                                                            crea il pacchetto di traduzione")
            println("  tools-extractor --index <index.json> <pacchetto.zip> <indirizzo del pacchetto> <nome della lingua>")
            println("                                                            aggiunge il pacchetto all'indice")
            exitProcess(1)
        }
    }
}

// Esce dal programma se il gioco non è valido, così chi la chiama riceve sempre un gioco verificato.
private fun checkGame(path: String): ImportResult.Valid {
    val file = File(path)
    if (!file.isFile) {
        println("File non trovato: ${file.absolutePath}")
        exitProcess(1)
    }
    when (val result = importGame(file.readBytes())) {
        is ImportResult.Valid -> {
            println("Valido: ${result.game.title}")
            printHeader(result.header)
            return result
        }
        is ImportResult.Rejected -> {
            println("Rifiutato: ${rejectMessage(result.reason)}")
            exitProcess(1)
        }
    }
}

// Il ciclo di gioco in console: si esegue fino alla richiesta di una riga, si stampa e si legge la risposta.
private fun play(game: ImportResult.Valid, translationFile: File?) {
    val machine = ZMachine(game.story)
    machine.directObjectVariable = loadSupportedGames().find { it.id == game.game.id }?.directObjectVariable
    var help: GameHelp? = loadGameHelp(game.game.id, "en")
    if (translationFile != null) {
        val catalog = catalogFromJson(readExisting(translationFile))
        if (!matchesGame(catalog, game.game.id, game.game.release, game.game.serial)) {
            println("La traduzione è per un'altra versione del gioco: ${catalog.game} r${catalog.release}/${catalog.serial}")
            exitProcess(1)
        }
        machine.translation = loadTranslation(catalog)
        help = loadGameHelp(catalog.game, catalog.language)
    }
    // In console il comando "save" scrive <id>.qzl nella cartella da cui si lancia; "restore" lo rilegge.
    val saveFile = File("${game.game.id}.qzl")
    machine.onSave = { data -> saveFile.writeBytes(data); true }
    machine.onRestore = { if (saveFile.isFile) saveFile.readBytes() else null }
    println()
    while (true) {
        val state = machine.run()
        print(machine.takeOutput())
        if (state == RunState.FINISHED) break
        // Una pipe di PowerShell mette all'inizio un segno di codifica (BOM) che il gioco non capirebbe.
        var line = readlnOrNull()?.trimStart('\uFEFF', '\u00FF') ?: break
        while (help != null && help.isHelpCommand(line)) {
            print(help.text() + "\n>")
            line = readlnOrNull() ?: return
        }
        machine.provideInput(line)
    }
}

// Il file contiene il testo del gioco commerciale: va tenuto in games/, che git ignora.
private fun exportStrings(game: ImportResult.Valid, output: File) {
    val strings = extractStrings(game.story)
    val catalog = buildCatalog(game.game, strings)
    output.absoluteFile.parentFile?.mkdirs()
    output.writeText(catalogToJson(catalog))
    println()
    println("Testi estratti: ${strings.size}")
    for ((kind, group) in strings.groupBy { it.kind }) {
        println("  ${kind.name.lowercase().padEnd(10)} ${group.size}")
    }
    println("  diversi     ${strings.map { it.text }.distinct().size}")
    println("  parole      ${strings.sumOf { it.text.split(Regex("\\s+")).count { word -> word.isNotEmpty() } }}")
    println("  caratteri   ${strings.sumOf { it.text.length }}")
    println("Scritto ${output.absolutePath} (${output.length() / 1024} KB)")
}

private fun exportSheet(catalogFile: File, output: File) {
    val catalog = catalogFromJson(readExisting(catalogFile))
    output.absoluteFile.parentFile?.mkdirs()
    output.bufferedWriter().use { writeSheet(catalog, it) }
    println("Foglio con ${catalog.strings.size} testi: ${output.absolutePath}")
}

private fun importSheet(catalogFile: File, sheet: File, language: String, output: File) {
    val original = catalogFromJson(readExisting(catalogFile))
    // Excel salva il CSV con un segno di codifica (BOM) all'inizio, che rovinerebbe il nome della prima colonna.
    val text = readExisting(sheet).removePrefix("\uFEFF")
    val result = readSheet(original, text.reader(), language)
    output.absoluteFile.parentFile?.mkdirs()
    output.writeText(catalogToJson(result.catalog))
    println("Tradotti e rivisti: ${result.translated}")
    println("Solo bozza:         ${result.fromDraft}")
    println("Ancora in inglese:  ${result.missing}")
    println("Scritto ${output.absolutePath}")
}

private fun pack(stringsFile: File, version: String, authors: String, contact: String, output: File) {
    val json = readExisting(stringsFile)
    val number = version.toIntOrNull()
    if (number == null || number < 1) {
        println("La versione del pacchetto deve essere un numero da 1 in su: $version")
        exitProcess(1)
    }
    buildPack(catalogFromJson(json), json, number, authors.split(",").map { it.trim() }, contact, output)
    println("Scritto ${output.absolutePath}")
}

// Aggiunge il pacchetto all'indice, o lo sostituisce se c'era già per lo stesso gioco, versione e lingua.
private fun addToIndex(indexFile: File, packFile: File, url: String, languageName: String) {
    if (!packFile.isFile) {
        println("File non trovato: ${packFile.absolutePath}")
        exitProcess(1)
    }
    val zip = packFile.readBytes()
    val info = readZipEntry(zip, PACK_INFO_FILE)?.let { parsePackInfo(it.decodeToString()) }
    if (info == null || readTranslationPackage(zip) == null) {
        println("Non è un pacchetto di traduzione valido: ${packFile.absolutePath}")
        exitProcess(1)
    }
    val pack = AvailablePack(info.game, info.release, info.serial, info.language, languageName, info.version, url, sha256Hex(zip))
    val old = if (indexFile.isFile) parseTranslationIndex(indexFile.readText()).packs else emptyList()
    val others = old.filterNot { it.game == pack.game && it.release == pack.release && it.serial == pack.serial && it.language == pack.language }
    indexFile.absoluteFile.parentFile?.mkdirs()
    indexFile.writeText(translationIndexToJson(TranslationIndex(others + pack)))
    println("Indice aggiornato: ${pack.game} ${pack.language} v${pack.version}, sha256 ${pack.sha256}")
}

private fun readExisting(file: File): String {
    if (!file.isFile) {
        println("File non trovato: ${file.absolutePath}")
        exitProcess(1)
    }
    return file.readText()
}

private fun printLibrary(library: GameLibrary) {
    val entries = library.list()
    println("Giochi nella libreria: ${entries.size}")
    for (entry in entries) {
        println("  ${entry.game.id}  ${entry.game.title}  r${entry.game.release}/${entry.game.serial}  ${entry.status}")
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
