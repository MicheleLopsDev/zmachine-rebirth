package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class ObjectMarksTest {
    private val sack = ObjectWords("sacco marrone", listOf("sacco"), "sacco")
    private val water = ObjectWords("quantità d'acqua", listOf("acqua"), "acqua")

    @Test
    fun `il nome intero vince sulla parola sola`() {
        val marked = markObjectWords("Sul tavolo c'è un sacco marrone.", listOf(sack))
        assertEquals("Sul tavolo c'è un ${markedObject("sacco marrone", "sacco")}.", marked)
    }

    @Test
    fun `la parola sola si trova anche senza il nome intero`() {
        val marked = markObjectWords("Il sacco è vuoto.", listOf(sack))
        assertEquals("Il ${markedObject("sacco", "sacco")} è vuoto.", marked)
    }

    @Test
    fun `solo parole intere e senza badare alle maiuscole`() {
        assertEquals("Un saccoccio.", markObjectWords("Un saccoccio.", listOf(sack)))
        assertEquals("${markedObject("Sacco", "sacco")}: preso.", markObjectWords("Sacco: preso.", listOf(sack)))
    }

    @Test
    fun `gli accenti e gli apostrofi non danno fastidio`() {
        val marked = markObjectWords("Una quantità d'acqua.", listOf(water))
        assertEquals("Una ${markedObject("quantità d'acqua", "acqua")}.", marked)
    }

    @Test
    fun `le parti già marcate restano come sono`() {
        val text = "Apri il ${markedObject("sacco marrone", "sacco")} e il sacco."
        val expected = "Apri il ${markedObject("sacco marrone", "sacco")} e il ${markedObject("sacco", "sacco")}."
        assertEquals(expected, markObjectWords(text, listOf(sack)))
    }

    @Test
    fun `senza oggetti il testo non cambia`() {
        assertEquals("Nulla di speciale.", markObjectWords("Nulla di speciale.", emptyList()))
    }
}
