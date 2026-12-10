package io.github.michelelopsdev.zmachinerebirth.ui

import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GameFontsTest {
    private val fonts = loadFonts()

    @Test
    fun `ogni carattere di fonts json ha i suoi file`() {
        for (font in fonts) assertNotNull(fontFiles(font.id), font.id)
    }

    @Test
    fun `il carattere predefinito esiste`() {
        assertNotNull(fontFiles(ReadingSettings().fontId))
    }

    @Test
    fun `ogni carattere ha la sua licenza OFL`() {
        for (font in fonts) {
            assertTrue("SIL OPEN FONT LICENSE" in readResourceText(font.licenseFile), font.id)
        }
    }

    @Test
    fun `i caratteri sono i cinque scelti`() {
        assertEquals(5, fonts.size)
    }
}
