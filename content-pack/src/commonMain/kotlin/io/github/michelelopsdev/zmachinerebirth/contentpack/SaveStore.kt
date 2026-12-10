package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.json.Json

private const val SAVE_FILE = "save.qzl"
private const val AUTOSAVE_FILE = "autosave.qzl"
private const val TRANSCRIPT_FILE = "transcript.txt"
private const val MAP_FILE = "map.json"

// Il testo che si rivede quando si riprende una partita: basta la parte finale.
private const val TRANSCRIPT_MAX_LENGTH = 20_000

class Autosave(val state: ByteArray, val transcript: String)

// I salvataggi di ogni gioco, in <cartella privata>/saves/<id>/. Stanno fuori dalla libreria,
// così reimportare o rimuovere un gioco non li cancella.
class SaveStore(privateFolder: String) {
    private val savesFolder = "$privateFolder/saves"

    // Il salvataggio fatto con il comando "save" del gioco: un solo spazio per gioco, in formato Quetzal.
    fun save(gameId: String, data: ByteArray) {
        writeFile("$savesFolder/$gameId/$SAVE_FILE", data)
    }

    fun load(gameId: String): ByteArray? = readFile("$savesFolder/$gameId/$SAVE_FILE")

    fun writeAutosave(gameId: String, state: ByteArray, transcript: String) {
        writeFile("$savesFolder/$gameId/$AUTOSAVE_FILE", state)
        writeFile("$savesFolder/$gameId/$TRANSCRIPT_FILE", transcript.takeLast(TRANSCRIPT_MAX_LENGTH).encodeToByteArray())
    }

    fun readAutosave(gameId: String): Autosave? {
        val state = readFile("$savesFolder/$gameId/$AUTOSAVE_FILE") ?: return null
        val transcript = readFile("$savesFolder/$gameId/$TRANSCRIPT_FILE")?.decodeToString() ?: ""
        return Autosave(state, transcript)
    }

    // Cancella salvataggio, salvataggio automatico e mappa di un solo gioco.
    fun deleteGame(gameId: String) {
        deleteFolder("$savesFolder/$gameId")
    }

    // Cancella salvataggi, salvataggi automatici e mappe di tutti i giochi.
    fun deleteAll() {
        deleteFolder(savesFolder)
    }

    // Ricominciando la partita si ricomincia anche la mappa.
    fun deleteAutosave(gameId: String) {
        deleteFile("$savesFolder/$gameId/$AUTOSAVE_FILE")
        deleteFile("$savesFolder/$gameId/$TRANSCRIPT_FILE")
        deleteFile("$savesFolder/$gameId/$MAP_FILE")
    }

    // La mappa delle stanze visitate (docs/26-mappa.md). Un file rovinato vale come nessuna mappa.
    fun writeMap(gameId: String, map: GameMap) {
        writeFile("$savesFolder/$gameId/$MAP_FILE", Json.encodeToString(map).encodeToByteArray())
    }

    fun readMap(gameId: String): GameMap? {
        val content = readFile("$savesFolder/$gameId/$MAP_FILE") ?: return null
        return runCatching { Json.decodeFromString<GameMap>(content.decodeToString()) }.getOrNull()
    }
}
