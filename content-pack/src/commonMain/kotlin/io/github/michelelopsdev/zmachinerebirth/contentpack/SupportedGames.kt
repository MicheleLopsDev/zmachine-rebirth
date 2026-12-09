package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Una versione precisa di un gioco: solo con questa gli indirizzi dei pacchetti di traduzione combaciano.
@Serializable
data class SupportedGame(
    val id: String,
    val title: String,
    val archiveSha256: String,
    val storyPathInArchive: String,
    val storySha256: String,
    val version: Int,
    val release: Int,
    val serial: String,
    // In esadecimale, come lo mostrano i documenti e l'estrattore.
    val checksum: String,
)

// I valori stanno in supported-games.json e devono coincidere con docs/09-giochi-supportati.md.
fun loadSupportedGames(): List<SupportedGame> = parseSupportedGames(readResourceText("supported-games.json"))

fun parseSupportedGames(json: String): List<SupportedGame> = Json.decodeFromString(json)
