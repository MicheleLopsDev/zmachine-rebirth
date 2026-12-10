package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ogni scelta si applica e si salva subito: l'anteprima in fondo mostra l'effetto.
@Composable
fun SettingsScreen(
    settings: ReadingSettings,
    themes: Themes,
    fonts: List<FontInfo>,
    palette: Palette,
    text: UiText,
    onChange: (ReadingSettings) -> Unit,
    onAbout: () -> Unit,
    onResetAll: () -> Unit,
    onBack: () -> Unit,
) {
    var isAskingReset by remember { mutableStateOf(false) }
    val uiStyle = TextStyle(color = palette.text, fontSize = 16.sp)
    val titleStyle = TextStyle(color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    val gameStyle = gameTextStyle(settings, palette)
    val currentTextColor = if (palette.isDark) settings.textColorDark else settings.textColorLight

    @Composable
    fun Section(title: String, choices: @Composable () -> Unit) {
        Spacer(Modifier.height(16.dp))
        BasicText(title, style = titleStyle)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            choices()
        }
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SimpleButton(text.close, palette, onClick = onBack)
            Spacer(Modifier.width(16.dp))
            BasicText(text.settings, style = TextStyle(color = palette.text, fontSize = 24.sp))
        }

        Section(text.theme) {
            val themeNames = mapOf(
                ThemeChoice.SYSTEM to text.themeSystem,
                ThemeChoice.LIGHT to text.themeLight,
                ThemeChoice.DARK to text.themeDark,
            )
            for ((choice, name) in themeNames) {
                SimpleButton(name, palette, selected = settings.theme == choice) {
                    onChange(settings.copy(theme = choice))
                }
            }
        }

        // Ogni carattere è scritto con sé stesso, così si vede com'è prima di sceglierlo.
        Section(text.font) {
            for (font in fonts) {
                val style = TextStyle(color = palette.text, fontSize = 16.sp, fontFamily = gameFontFamily(font.id))
                SimpleButton(font.name, palette, selected = settings.fontId == font.id, style = style) {
                    onChange(settings.copy(fontId = font.id))
                }
            }
        }

        Section(text.fontSize) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SimpleButton("A−", palette) {
                    onChange(settings.copy(fontSize = (settings.fontSize - 1).coerceAtLeast(MIN_FONT_SIZE)))
                }
                BasicText(settings.fontSize.toString(), style = uiStyle, modifier = Modifier.padding(horizontal = 16.dp))
                SimpleButton("A+", palette) {
                    onChange(settings.copy(fontSize = (settings.fontSize + 1).coerceAtMost(MAX_FONT_SIZE)))
                }
            }
        }

        Section(text.bold) {
            SimpleButton(text.no, palette, selected = !settings.bold) { onChange(settings.copy(bold = false)) }
            SimpleButton(text.yes, palette, selected = settings.bold) { onChange(settings.copy(bold = true)) }
        }

        Section(text.sounds) {
            SimpleButton(text.no, palette, selected = !settings.sounds) { onChange(settings.copy(sounds = false)) }
            SimpleButton(text.yes, palette, selected = settings.sounds) { onChange(settings.copy(sounds = true)) }
        }

        Section(text.animatedText) {
            SimpleButton(text.no, palette, selected = !settings.animatedText) { onChange(settings.copy(animatedText = false)) }
            SimpleButton(text.yes, palette, selected = settings.animatedText) { onChange(settings.copy(animatedText = true)) }
        }

        Section(text.lineHeight) {
            val names = listOf(text.lineHeightNormal, text.lineHeightWide, text.lineHeightWider)
            LINE_HEIGHTS.zip(names).forEach { (value, name) ->
                SimpleButton(name, palette, selected = settings.lineHeight == value) {
                    onChange(settings.copy(lineHeight = value))
                }
            }
        }

        // La tavolozza cambia con il tema; ogni nome è scritto nel suo colore.
        Section(text.textColor) {
            val colors = themes.colorsFor(palette.isDark).textColors
            for (color in colors) {
                val isSelected = color.id == currentTextColor || (currentTextColor !in colors.map { it.id } && color == colors.first())
                val style = TextStyle(color = parseColor(color.color), fontSize = 16.sp)
                SimpleButton(color.name, palette, selected = isSelected, style = style) {
                    onChange(
                        if (palette.isDark) settings.copy(textColorDark = color.id)
                        else settings.copy(textColorLight = color.id),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        BasicText(text.preview, style = titleStyle)
        Spacer(Modifier.height(8.dp))
        BasicText(
            text = gameText(
                text.previewText,
                SpanStyle(color = palette.command, fontWeight = FontWeight.Bold),
                SpanStyle(color = palette.objectName, fontStyle = FontStyle.Italic),
            ),
            style = gameStyle,
            modifier = Modifier.fillMaxWidth().border(1.dp, palette.border).background(palette.background).padding(12.dp),
        )

        Spacer(Modifier.height(24.dp))
        SimpleButton(text.about, palette, onClick = onAbout)

        // Cancellare tutto non si può annullare: serve una seconda conferma.
        Spacer(Modifier.height(24.dp))
        if (isAskingReset) {
            BasicText(text.resetAllQuestion, style = uiStyle)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SimpleButton(text.resetAllConfirm, palette) {
                    isAskingReset = false
                    onResetAll()
                }
                SimpleButton(text.no, palette) { isAskingReset = false }
            }
        } else {
            SimpleButton(text.resetAll, palette) { isAskingReset = true }
        }
    }
}
