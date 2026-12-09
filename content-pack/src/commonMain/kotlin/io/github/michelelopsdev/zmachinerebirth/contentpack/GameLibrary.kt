package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val STORY_FILE = "story.dat"
private const val INFO_FILE = "game.json"

private val libraryJson = Json { prettyPrint = true }

// I giochi installati, uno per sottocartella: <cartella privata>/library/<id>/ (docs/14-sessione-2-libreria.md).
class GameLibrary(privateFolder: String) {
    private val libraryFolder = "$privateFolder/library"

    // Accetta solo un ImportResult.Valid: un gioco che non ha passato i controlli non si può installare.
    fun install(result: ImportResult.Valid): InstalledGame {
        val game = result.game
        val installed = InstalledGame(
            id = game.id,
            title = game.title,
            release = game.release,
            serial = game.serial,
            storySha256 = game.storySha256,
        )
        // Prima la storia e poi game.json: una cartella senza game.json viene ignorata,
        // quindi un'installazione interrotta non compare mai nella libreria.
        writeFile(storyPath(game.id), result.story)
        writeFile(infoPath(game.id), libraryJson.encodeToString(installed).encodeToByteArray())
        return installed
    }

    fun list(): List<LibraryEntry> = listFolders(libraryFolder).sorted().mapNotNull { readEntry(it) }

    fun readStory(id: String): ByteArray? = readFile(storyPath(id))

    fun remove(id: String) {
        deleteFolder("$libraryFolder/$id")
    }

    private fun readEntry(id: String): LibraryEntry? {
        val info = readFile(infoPath(id)) ?: return null
        val game = try {
            libraryJson.decodeFromString<InstalledGame>(info.decodeToString())
        } catch (exception: SerializationException) {
            // Un game.json rovinato non deve bloccare la libreria: il gioco si reimporta.
            return null
        }
        val status = if (fileExists(storyPath(id))) GameStatus.READY else GameStatus.NEEDS_REIMPORT
        return LibraryEntry(game, status)
    }

    private fun storyPath(id: String) = "$libraryFolder/$id/$STORY_FILE"

    private fun infoPath(id: String) = "$libraryFolder/$id/$INFO_FILE"
}
