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
        // Reimportando il gioco la lingua scelta resta.
        val previousLanguage = readEntry(game.id)?.game?.language
        val installed = InstalledGame(
            id = game.id,
            title = game.title,
            release = game.release,
            serial = game.serial,
            storySha256 = game.storySha256,
            language = previousLanguage,
        )
        // Prima la storia e poi game.json: una cartella senza game.json viene ignorata,
        // quindi un'installazione interrotta non compare mai nella libreria.
        writeFile(storyPath(game.id), result.story)
        writeInfo(installed)
        return installed
    }

    private fun writeInfo(game: InstalledGame) {
        writeFile(infoPath(game.id), libraryJson.encodeToString(game).encodeToByteArray())
    }

    fun list(): List<LibraryEntry> = listFolders(libraryFolder).sorted().mapNotNull { readEntry(it) }

    fun readStory(id: String): ByteArray? = readFile(storyPath(id))

    // Accetta un pacchetto zip (docs/30-pacchetti-traduzione.md) o un strings_<lingua>.json da solo,
    // ma solo se è per un gioco installato e per la stessa versione.
    // Restituisce il catalogo installato, oppure null se il file non va bene.
    fun installTranslation(file: ByteArray): StringCatalog? {
        val content = if (isZipArchive(file)) readTranslationPackage(file) ?: return null else file
        val catalog = try {
            catalogFromJson(content.decodeToString())
        } catch (exception: SerializationException) {
            return null
        }
        // La lingua diventa parte del nome del file: solo lettere, come "it" o "es".
        if (catalog.language.isEmpty() || !catalog.language.all { it.isLetter() }) return null
        val game = list().map { it.game }.firstOrNull { matchesGame(catalog, it.id, it.release, it.serial) } ?: return null
        // Una lingua per gioco: la nuova traduzione prende il posto di quella di prima.
        removeTranslation(game.id)
        writeFile(translationPath(game.id, catalog.language), content)
        writeInfo(game.copy(language = catalog.language))
        return catalog
    }

    fun readTranslation(id: String, language: String): StringCatalog? {
        val content = readFile(translationPath(id, language)) ?: return null
        return try {
            catalogFromJson(content.decodeToString())
        } catch (exception: SerializationException) {
            null
        }
    }

    // La traduzione della lingua scelta per il gioco, oppure null se si gioca in inglese.
    fun readChosenTranslation(id: String): StringCatalog? {
        val language = readEntry(id)?.game?.language ?: return null
        return readTranslation(id, language)
    }

    // Sceglie la lingua senza scaricare: null è l'inglese, e la traduzione resta sul telefono per dopo.
    // Una lingua si può scegliere solo se il suo file c'è già. Restituisce false se non c'è.
    fun chooseLanguage(id: String, language: String?): Boolean {
        val game = readEntry(id)?.game ?: return false
        if (language != null && readTranslation(id, language) == null) return false
        writeInfo(game.copy(language = language))
        return true
    }

    // Toglie solo la traduzione: il gioco resta e si gioca in inglese.
    fun removeTranslation(id: String) {
        val game = readEntry(id)?.game ?: return
        val language = game.language ?: return
        deleteFile(translationPath(id, language))
        writeInfo(game.copy(language = null))
    }

    fun remove(id: String) {
        deleteFolder("$libraryFolder/$id")
    }

    // Toglie tutti i giochi e le traduzioni importate, per ripartire da zero.
    fun removeAll() {
        deleteFolder(libraryFolder)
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

    private fun translationPath(id: String, language: String) = "$libraryFolder/$id/strings_$language.json"
}
