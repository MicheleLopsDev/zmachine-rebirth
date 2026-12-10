package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

// L'elenco dei pacchetti di traduzione pubblicati nel repository delle traduzioni
// (docs/30-pacchetti-traduzione.md). L'app lo scarica, mostra le lingue per i giochi installati
// e scarica il pacchetto scelto, controllandone l'impronta SHA-256.
@Serializable
data class AvailablePack(
    val game: String,
    val release: Int,
    val serial: String,
    val language: String,
    val languageName: String,
    val version: Int,
    val url: String,
    val sha256: String,
)

@Serializable
data class TranslationIndex(val packs: List<AvailablePack>)

@Serializable
data class TranslationSource(val indexUrl: String)

private val indexJson = Json { ignoreUnknownKeys = true; prettyPrint = true }

fun loadTranslationSource(): TranslationSource = indexJson.decodeFromString(readResourceText("translation-source.json"))

// Un indice rovinato vale come nessun pacchetto disponibile.
fun parseTranslationIndex(json: String): TranslationIndex =
    try {
        indexJson.decodeFromString(json)
    } catch (exception: SerializationException) {
        TranslationIndex(emptyList())
    } catch (exception: IllegalArgumentException) {
        TranslationIndex(emptyList())
    }

fun translationIndexToJson(index: TranslationIndex): String = indexJson.encodeToString(index)

// Solo i pacchetti per la stessa versione di un gioco installato: gli altri l'app li rifiuterebbe.
fun packsFor(index: TranslationIndex, games: List<InstalledGame>): List<Pair<InstalledGame, AvailablePack>> =
    games.flatMap { game ->
        index.packs
            .filter { it.game == game.id && it.release == game.release && it.serial == game.serial }
            .map { game to it }
    }

// Il pacchetto scaricato si installa solo se è proprio quello elencato nell'indice.
fun GameLibrary.installDownloadedPack(pack: AvailablePack, file: ByteArray): StringCatalog? {
    if (!sha256Hex(file).equals(pack.sha256, ignoreCase = true)) return null
    return installTranslation(file)
}
