package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.Serializable

// Il contenuto di game.json, scritto accanto al file della storia quando un gioco viene installato.
@Serializable
data class InstalledGame(
    val id: String,
    val title: String,
    val release: Int,
    val serial: String,
    val storySha256: String,
    // La lingua della traduzione scelta per questo gioco; null vuol dire in inglese, senza traduzione.
    val language: String? = null,
)
