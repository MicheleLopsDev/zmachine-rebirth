package io.github.michelelopsdev.zmachinerebirth.ui

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

const val MIN_FONT_SIZE = 12
const val MAX_FONT_SIZE = 28
val LINE_HEIGHTS = listOf(1.2f, 1.4f, 1.6f)

// Come il giocatore vuole leggere il gioco. Si salva in settings.properties insieme all'ultima partita.
// Il colore del testo si ricorda per ogni tema, così "Segui il sistema" ritrova il colore scelto di giorno e di notte.
data class ReadingSettings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val fontId: String = "jetbrains-mono",
    val fontSize: Int = 15,
    val bold: Boolean = false,
    val lineHeight: Float = LINE_HEIGHTS.first(),
    val textColorLight: String = "",
    val textColorDark: String = "",
    val sounds: Boolean = true,
    val animatedText: Boolean = true,
) {
    fun toSettingsMap(): Map<String, String> = mapOf(
        "theme" to theme.name.lowercase(),
        "font" to fontId,
        "fontSize" to fontSize.toString(),
        "bold" to bold.toString(),
        "lineHeight" to lineHeight.toString(),
        "textColorLight" to textColorLight,
        "textColorDark" to textColorDark,
        "sounds" to sounds.toString(),
        "animatedText" to animatedText.toString(),
    )
}

// Un valore mancante o sbagliato (per esempio scritto a mano nel file) diventa quello predefinito.
fun readingSettingsFrom(settings: Map<String, String>): ReadingSettings {
    val defaults = ReadingSettings()
    return ReadingSettings(
        theme = ThemeChoice.entries.find { it.name.lowercase() == settings["theme"] } ?: defaults.theme,
        fontId = settings["font"] ?: defaults.fontId,
        fontSize = settings["fontSize"]?.toIntOrNull()?.coerceIn(MIN_FONT_SIZE, MAX_FONT_SIZE) ?: defaults.fontSize,
        bold = settings["bold"]?.toBooleanStrictOrNull() ?: defaults.bold,
        lineHeight = settings["lineHeight"]?.toFloatOrNull()?.takeIf { it in LINE_HEIGHTS } ?: defaults.lineHeight,
        textColorLight = settings["textColorLight"] ?: defaults.textColorLight,
        textColorDark = settings["textColorDark"] ?: defaults.textColorDark,
        sounds = settings["sounds"]?.toBooleanStrictOrNull() ?: defaults.sounds,
        animatedText = settings["animatedText"]?.toBooleanStrictOrNull() ?: defaults.animatedText,
    )
}
