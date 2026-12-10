package io.github.michelelopsdev.zmachinerebirth.ui

import io.github.michelelopsdev.zmachinerebirth.contentpack.RejectReason
import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I testi dell'interfaccia stanno in ui-<lingua>.json, come tutte le risorse (docs/13-formato-delle-risorse.md).
@Serializable
data class UiText(
    val appTitle: String,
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
    val translationsWhere: String,
    val loadingTranslations: String,
    val noTranslations: String,
    val downloading: String,
    val downloadFailed: String,
    val tapToImport: String,
    val language: String,
    val english: String,
    val indexMissing: String,
    val removeGame: String,
    val removeGameQuestion: String,
    val removeGameOnly: String,
    val removeGameAndSaves: String,
    val gameRemoved: String,
    val translationRemoved: String,
    val settings: String,
    val close: String,
    val theme: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val font: String,
    val fontSize: String,
    val bold: String,
    val sounds: String,
    val animatedText: String,
    val savedTranslation: String,
    val yes: String,
    val no: String,
    val lineHeight: String,
    val lineHeightNormal: String,
    val lineHeightWide: String,
    val lineHeightWider: String,
    val textColor: String,
    val preview: String,
    val previewText: String,
    val previousCommand: String,
    val about: String,
    val resetAll: String,
    val resetAllQuestion: String,
    val resetAllConfirm: String,
    val openQuickCommands: String,
    val closeQuickCommands: String,
    val mapCommand: String,
    val mapUp: String,
    val mapDown: String,
    val mapInside: String,
    val mapOutside: String,
) {
    fun rejectMessage(reason: RejectReason): String = when (reason) {
        RejectReason.UNKNOWN_ARCHIVE -> unknownArchive
        RejectReason.MISSING_STORY -> missingStory
        RejectReason.UNKNOWN_STORY -> unknownStory
        RejectReason.HEADER_MISMATCH -> headerMismatch
    }
}

// I testi lunghi della schermata Informazioni stanno in about-<lingua>.json.
@Serializable
data class AboutText(
    val title: String,
    val version: String,
    val license: String,
    val sourceCode: String,
    val trademarks: String,
    val fontsTitle: String,
    val showLicense: String,
    val hideLicense: String,
)

fun loadAboutText(language: String = "it"): AboutText = Json.decodeFromString(readResourceText("about-$language.json"))

fun loadUiText(language: String = "it"): UiText = Json.decodeFromString(readResourceText("ui-$language.json"))
