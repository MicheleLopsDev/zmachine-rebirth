package io.github.michelelopsdev.zmachinerebirth.ui

import io.github.michelelopsdev.zmachinerebirth.contentpack.RejectReason
import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I testi dell'interfaccia stanno in ui-<lingua>.json, come tutte le risorse (docs/13-formato-delle-risorse.md).
@Serializable
data class UiText(
    val appTitle: String,
    val libraryEmpty: String,
    val importGame: String,
    val importDone: String,
    val needsReimport: String,
    val send: String,
    val back: String,
    val gameOver: String,
    val unknownArchive: String,
    val missingStory: String,
    val unknownStory: String,
    val headerMismatch: String,
    val engineError: String,
    val newGame: String,
    val importTranslation: String,
    val translationDone: String,
    val translationRejected: String,
) {
    fun rejectMessage(reason: RejectReason): String = when (reason) {
        RejectReason.UNKNOWN_ARCHIVE -> unknownArchive
        RejectReason.MISSING_STORY -> missingStory
        RejectReason.UNKNOWN_STORY -> unknownStory
        RejectReason.HEADER_MISMATCH -> headerMismatch
    }
}

fun loadUiText(language: String = "it"): UiText = Json.decodeFromString(readResourceText("ui-$language.json"))
