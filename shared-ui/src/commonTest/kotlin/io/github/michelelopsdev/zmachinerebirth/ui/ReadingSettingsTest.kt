package io.github.michelelopsdev.zmachinerebirth.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class ReadingSettingsTest {
    @Test
    fun `senza impostazioni salvate valgono quelle predefinite`() {
        assertEquals(ReadingSettings(), readingSettingsFrom(emptyMap()))
    }

    @Test
    fun `le impostazioni tornano uguali dopo il passaggio nel file`() {
        val settings = ReadingSettings(ThemeChoice.DARK, "literata", 20, true, 1.4f, "sepia", "amber")
        assertEquals(settings, readingSettingsFrom(settings.toSettingsMap()))
    }

    @Test
    fun `i valori sbagliati diventano quelli predefiniti`() {
        val broken = mapOf("theme" to "viola", "fontSize" to "grande", "bold" to "forse", "lineHeight" to "3")
        assertEquals(ReadingSettings(), readingSettingsFrom(broken))
    }

    @Test
    fun `la dimensione resta tra il minimo e il massimo`() {
        assertEquals(MAX_FONT_SIZE, readingSettingsFrom(mapOf("fontSize" to "99")).fontSize)
        assertEquals(MIN_FONT_SIZE, readingSettingsFrom(mapOf("fontSize" to "2")).fontSize)
    }

    @Test
    fun `le altre chiavi del file non danno fastidio`() {
        val settings = readingSettingsFrom(mapOf("lastGameId" to "zork1", "theme" to "light"))
        assertEquals(ThemeChoice.LIGHT, settings.theme)
    }
}
