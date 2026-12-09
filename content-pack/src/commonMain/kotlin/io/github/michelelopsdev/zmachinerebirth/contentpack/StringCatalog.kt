package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.StoryString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Il catalogo dei testi di una storia in una lingua: strings_en.json è estratto dal file del gioco,
// strings_it.json, strings_es.json... sono la sua copia tradotta (docs/18-estrazione-testi.md).
@Serializable
data class StringCatalog(
    val game: String,
    val release: Int,
    val serial: String,
    val checksum: String,
    val language: String,
    val strings: List<CatalogString>,
)

@Serializable
data class CatalogString(
    // In esadecimale, come negli altri documenti: è la chiave che lega la traduzione al testo originale.
    val address: String,
    // print, print_ret, high oppure object.
    val kind: String,
    val text: String,
    // Solo per i nomi degli oggetti.
    val objectNumber: Int? = null,
    // Aiuto per chi traduce: i testi stampati vicino, o se l'oggetto è una stanza.
    val context: String? = null,
)

private val catalogJson = Json {
    prettyPrint = true
    explicitNulls = false
}

fun buildCatalog(game: SupportedGame, strings: List<StoryString>, language: String = "en"): StringCatalog =
    StringCatalog(
        game = game.id,
        release = game.release,
        serial = game.serial,
        checksum = game.checksum,
        language = language,
        strings = strings.map { string ->
            CatalogString(
                address = string.address.toString(16),
                kind = string.kind.name.lowercase(),
                text = string.text,
                objectNumber = if (string.objectNumber > 0) string.objectNumber else null,
                context = string.context.ifEmpty { null },
            )
        },
    )

fun catalogToJson(catalog: StringCatalog): String = catalogJson.encodeToString(catalog)

fun catalogFromJson(json: String): StringCatalog = catalogJson.decodeFromString(json)
