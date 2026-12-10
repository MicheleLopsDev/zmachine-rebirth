package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

// Un pacchetto di traduzione è uno zip separato dall'app, come le patch amatoriali (docs/30-pacchetti-traduzione.md):
// pack.json dice per quale gioco e lingua è, strings_<lingua>.json contiene i testi.
const val PACK_INFO_FILE = "pack.json"

@Serializable
data class PackInfo(
    val game: String,
    val release: Int,
    val serial: String,
    val language: String,
    val version: Int,
    val title: String,
    val authors: List<String>,
)

private val packJson = Json { ignoreUnknownKeys = true; prettyPrint = true }

fun parsePackInfo(json: String): PackInfo = packJson.decodeFromString(json)

fun packInfoToJson(info: PackInfo): String = packJson.encodeToString(info)

fun stringsFileName(language: String) = "strings_$language.json"

// Restituisce il file dei testi del pacchetto, oppure null se manca pack.json o i testi
// non sono per lo stesso gioco, versione e lingua dichiarati in pack.json.
fun readTranslationPackage(zip: ByteArray): ByteArray? {
    val infoFile = readZipEntry(zip, PACK_INFO_FILE) ?: return null
    return try {
        val info = parsePackInfo(infoFile.decodeToString())
        val strings = readZipEntry(zip, stringsFileName(info.language)) ?: return null
        val catalog = catalogFromJson(strings.decodeToString())
        val isSameGame = matchesGame(catalog, info.game, info.release, info.serial) && catalog.language == info.language
        if (isSameGame) strings else null
    } catch (exception: SerializationException) {
        null
    } catch (exception: IllegalArgumentException) {
        null
    }
}
