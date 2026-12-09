package io.github.michelelopsdev.zmachinerebirth.contentpack

private const val SAVE_FILE = "save.qzl"
private const val AUTOSAVE_FILE = "autosave.qzl"
private const val TRANSCRIPT_FILE = "transcript.txt"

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

    fun deleteAutosave(gameId: String) {
        deleteFile("$savesFolder/$gameId/$AUTOSAVE_FILE")
        deleteFile("$savesFolder/$gameId/$TRANSCRIPT_FILE")
    }
}
