package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.CommandMap
import io.github.michelelopsdev.zmachinerebirth.engine.Gender
import io.github.michelelopsdev.zmachinerebirth.engine.Translation
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Una traduzione è fatta di tre file (docs/20-gioco-tradotto.md):
// strings_<lingua>.json, tradotto dal testo del gioco: si importa da un pacchetto zip separato (docs/30-pacchetti-traduzione.md)
// o da solo, e non sta mai nel repository dell'app;
// objects_<lingua>.json e input_<lingua>.json stanno sempre nelle risorse dell'app.

// Il genere di ogni oggetto, per numero: m, f, mp (maschile plurale), fp (femminile plurale).
@Serializable
data class ObjectGenders(
    val game: String,
    val language: String,
    val objects: Map<String, String>,
)

@Serializable
data class InputWords(
    val game: String,
    val language: String,
    val ignore: List<String>,
    val alone: Map<String, String>,
    val words: Map<String, String>,
)

private val resourceJson = Json { ignoreUnknownKeys = true }

fun parseObjectGenders(json: String): ObjectGenders = resourceJson.decodeFromString(json)

fun parseInputWords(json: String): InputWords = resourceJson.decodeFromString(json)

// La traduzione vale solo per la stessa versione del gioco: altrimenti gli indirizzi non combaciano.
fun matchesGame(catalog: StringCatalog, id: String, release: Int, serial: String): Boolean =
    catalog.game == id && catalog.release == release && catalog.serial == serial

fun buildTranslation(catalog: StringCatalog, genders: ObjectGenders?, input: InputWords?): Translation =
    Translation(
        language = catalog.language,
        texts = catalog.strings.associate { it.address.toInt(16) to it.text },
        genders = genders?.objects.orEmpty().map { (number, gender) -> number.toInt() to parseGender(gender) }.toMap(),
        commands = CommandMap(
            ignored = input?.ignore.orEmpty().toSet(),
            alone = input?.alone.orEmpty(),
            words = input?.words.orEmpty(),
        ),
    )

private fun parseGender(value: String): Gender = when (value) {
    "f" -> Gender.FEMALE
    "mp" -> Gender.MALE_PLURAL
    "fp" -> Gender.FEMALE_PLURAL
    else -> Gender.MALE
}

// I file delle risorse per una lingua: se un gioco non li ha ancora, la traduzione funziona lo stesso
// ma senza articoli accordati e con i comandi in inglese.
fun loadTranslation(catalog: StringCatalog): Translation {
    val folder = "translations/${catalog.game}"
    val genders = readResourceTextOrNull("$folder/objects_${catalog.language}.json")?.let { parseObjectGenders(it) }
    val input = readResourceTextOrNull("$folder/input_${catalog.language}.json")?.let { parseInputWords(it) }
    return buildTranslation(catalog, genders, input)
}

internal fun readResourceTextOrNull(name: String): String? =
    try {
        readResourceText(name)
    } catch (exception: IllegalStateException) {
        null
    }
