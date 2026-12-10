package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapDrawingTest {
    private val names = mapOf(1 to "Casa", 2 to "Nord", 3 to "Est", 4 to "Soffitta", 5 to "Lontano", 6 to "Nordest")
    private val labels = MapLabels("sopra", "sotto", "dentro", "fuori")
    private fun draw(map: GameMap, current: Int) = drawMap(map, current, { names.getValue(it) }, labels)

    @Test
    fun `la stanza attuale ha il più e le vicine un numero`() {
        val map = GameMap().visit(1).record(1, "north", 2).record(2, "south", 1).record(1, "east", 3)
        assertEquals(
            listOf(
                "[1]",
                " |",
                "[+]----[2]",
                "",
                "+  Casa",
                "1  Nord",
                "2  Est",
            ),
            draw(map, 1),
        )
    }

    @Test
    fun `un passaggio vale anche al contrario`() {
        val map = GameMap().visit(1).record(1, "east", 3)
        assertEquals(listOf("[1]----[+]", "", "+  Est", "1  Casa"), draw(map, 3))
    }

    @Test
    fun `su e giù vanno nella legenda e accanto alla stanza`() {
        val map = GameMap().visit(1).record(1, "up", 4)
        assertEquals(listOf("[+]^", "", "+  Casa (sopra: Soffitta)", "1  Soffitta (sotto: Casa)"), draw(map, 1))
    }

    @Test
    fun `le diagonali hanno la barra`() {
        val map = GameMap().visit(1).record(1, "ne", 6)
        val drawing = draw(map, 1)
        assertEquals(listOf("       [1]", "    /", "[+]"), drawing.take(3))
    }

    @Test
    fun `si disegnano solo le stanze fino a due passi`() {
        val map = GameMap().visit(1).record(1, "north", 2).record(2, "north", 5).record(5, "north", 6)
        val drawing = draw(map, 1)
        assertTrue(drawing.any { "Lontano" in it })
        assertTrue(drawing.none { "Nordest" in it })
    }

    @Test
    fun `due stanze nella stessa casella non si sovrappongono`() {
        // Come in Zork: a est e poi a nord si arriva in un posto diverso che a nord e poi a est.
        val map = GameMap().visit(1).record(1, "east", 3).record(3, "north", 5).record(1, "north", 2).record(2, "east", 6)
        val drawing = draw(map, 1)
        // Le cinque stanze sono nella legenda, ma sulla griglia ce ne stanno quattro.
        assertEquals(5, drawing.count { it.isNotEmpty() && (it[0] == '+' || it[0].isDigit()) })
        assertEquals(4, drawing.sumOf { line -> line.count { it == '[' } })
    }
}
