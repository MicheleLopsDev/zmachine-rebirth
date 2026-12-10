package io.github.michelelopsdev.zmachinerebirth.ui

import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaletteTest {
    private val themes = loadThemes()

    // Rapporto di contrasto delle linee guida WCAG 2: va da 1 (stesso colore) a 21 (nero su bianco).
    private fun luminance(hex: String): Double {
        val value = hex.removePrefix("#").toInt(16)
        val channels = listOf(value shr 16 and 0xFF, value shr 8 and 0xFF, value and 0xFF).map {
            val c = it / 255.0
            if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channels[0] + 0.7152 * channels[1] + 0.0722 * channels[2]
    }

    private fun contrast(a: String, b: String): Double {
        val (light, dark) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (light + 0.05) / (dark + 0.05)
    }

    @Test
    fun `ogni colore del testo si legge bene sullo sfondo del suo tema`() {
        for (colors in listOf(themes.light, themes.dark)) {
            val all = colors.textColors.map { it.name to it.color } + ("comandi" to colors.command) + ("oggetti" to colors.objectName)
            for ((name, color) in all) {
                val ratio = contrast(color, colors.background)
                assertTrue(ratio >= 4.5, "$name ha contrasto $ratio, serve almeno 4,5")
            }
        }
    }

    @Test
    fun `un colore sconosciuto diventa il primo della tavolozza`() {
        val palette = themes.palette(isDark = true, textColorId = "inesistente")
        assertEquals(parseColor(themes.dark.textColors.first().color), palette.text)
    }

    @Test
    fun `il colore scelto viene usato`() {
        val palette = themes.palette(isDark = false, textColorId = "sepia")
        assertEquals(parseColor("#5B4636"), palette.text)
    }
}
