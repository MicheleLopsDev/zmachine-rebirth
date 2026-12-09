package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// La guida che compare quando il giocatore scrive il comando di aiuto: "aiuto" in italiano, "help" in inglese.
// "help" vale in tutte le lingue, perché Zork I non conosce quella parola.
// Non arriva al gioco: la mostra l'app. Il testo sta in translations/<gioco>/help_<lingua>.json.
@Serializable
data class GameHelp(
    val game: String,
    val language: String,
    val command: String,
    val sections: List<HelpSection>,
) {
    fun isHelpCommand(line: String): Boolean {
        val word = line.trim().lowercase()
        return word == command || word == "help"
    }

    fun text(): String = sections.joinToString("\n") { section ->
        section.title.uppercase() + "\n" + section.lines.joinToString("") { "  $it\n" }
    }
}

@Serializable
data class HelpSection(val title: String, val lines: List<String>)

fun parseGameHelp(json: String): GameHelp = Json.decodeFromString(json)

fun loadGameHelp(gameId: String, language: String): GameHelp? =
    readResourceTextOrNull("translations/$gameId/help_$language.json")?.let { parseGameHelp(it) }
