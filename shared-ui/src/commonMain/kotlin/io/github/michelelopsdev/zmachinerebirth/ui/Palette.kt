package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.ui.graphics.Color
import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I colori dei temi stanno in themes.json, come tutte le risorse (docs/22-tema-e-caratteri.md).
@Serializable
data class TextColor(val id: String, val name: String, val color: String)

@Serializable
data class ThemeColors(
    val background: String,
    val border: String,
    val statusBar: String,
    val command: String,
    val objectName: String,
    val textColors: List<TextColor>,
)

@Serializable
data class Themes(val light: ThemeColors, val dark: ThemeColors)

fun loadThemes(): Themes = Json.decodeFromString(readResourceText("themes.json"))

// I colori pronti per Compose, scelti tra quelli del tema.
data class Palette(
    val isDark: Boolean,
    val background: Color,
    val border: Color,
    val statusBar: Color,
    val command: Color,
    val objectName: Color,
    val text: Color,
)

fun Themes.colorsFor(isDark: Boolean): ThemeColors = if (isDark) dark else light

// Un colore che non è del tema (per esempio di una versione precedente) diventa il primo della tavolozza.
fun Themes.palette(isDark: Boolean, textColorId: String): Palette {
    val colors = colorsFor(isDark)
    val textColor = colors.textColors.find { it.id == textColorId } ?: colors.textColors.first()
    return Palette(
        isDark = isDark,
        background = parseColor(colors.background),
        border = parseColor(colors.border),
        statusBar = parseColor(colors.statusBar),
        command = parseColor(colors.command),
        objectName = parseColor(colors.objectName),
        text = parseColor(textColor.color),
    )
}

// Da "#RRGGBB" a Color, sempre opaco.
fun parseColor(hex: String): Color = Color(0xFF000000 or hex.removePrefix("#").toLong(16))
