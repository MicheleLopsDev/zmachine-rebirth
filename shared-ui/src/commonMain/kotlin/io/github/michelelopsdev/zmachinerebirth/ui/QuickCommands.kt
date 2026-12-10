package io.github.michelelopsdev.zmachinerebirth.ui

import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I pulsanti del pannello "+" stanno in quick-commands-<lingua>.json (docs/24-comandi-rapidi.md).
// needsObject: il testo resta nel campo perché manca l'oggetto ("prendi "), altrimenti il comando parte subito.
@Serializable
data class QuickCommand(val label: String, val text: String, val needsObject: Boolean = false)

// directions sono i nove pulsanti della rosa dei venti, letti a gruppi di tre.
@Serializable
data class QuickCommands(
    val directions: List<QuickCommand>,
    val vertical: List<QuickCommand>,
    val commands: List<QuickCommand>,
)

// Per una lingua senza il suo file si usano i pulsanti in inglese.
fun loadQuickCommands(language: String): QuickCommands {
    val json = runCatching { readResourceText("quick-commands-$language.json") }
        .getOrElse { readResourceText("quick-commands-en.json") }
    return Json.decodeFromString(json)
}
