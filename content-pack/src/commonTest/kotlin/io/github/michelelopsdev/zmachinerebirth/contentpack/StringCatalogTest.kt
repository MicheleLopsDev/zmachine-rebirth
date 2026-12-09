package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.StoryString
import io.github.michelelopsdev.zmachinerebirth.engine.StringKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class StringCatalogTest {
    private val game = SupportedGame("zork1", "Zork I", "a", "zork1/data/zork1.dat", "b", 3, 88, "840726", "a129")

    @Test
    fun `il catalogo si scrive e si rilegge uguale`() {
        val strings = listOf(
            StoryString(0x4e3c, StringKind.PRINT_RET, "Nothing happens."),
            StoryString(0xbb9, StringKind.OBJECT, "brass lantern", objectNumber = 12),
        )
        val catalog = buildCatalog(game, strings)
        assertEquals(catalog, catalogFromJson(catalogToJson(catalog)))
        assertEquals("4e3c", catalog.strings[0].address)
        assertEquals("print_ret", catalog.strings[0].kind)
        assertNull(catalog.strings[0].objectNumber)
        assertEquals(12, catalog.strings[1].objectNumber)
    }

    @Test
    fun `il numero dell'oggetto manca nel json delle stringhe normali`() {
        val catalog = buildCatalog(game, listOf(StoryString(0x10, StringKind.HIGH, "A long text.")))
        assertFalse("objectNumber" in catalogToJson(catalog))
    }
}
