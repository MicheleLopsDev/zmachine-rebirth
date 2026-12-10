package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import kotlin.test.Test
import kotlin.test.assertEquals

class TranscriptTextTest {
    private val transcript = "Ovest della casa\nSei in un campo aperto.\n\n>apri la cassetta\nAprendo la cassetta trovi un volantino.\n\n>nord\nNord della casa\n\n>"

    @Test
    fun `solo le righe del giocatore sono evidenziate`() {
        val style = SpanStyle(fontWeight = FontWeight.Bold)
        val highlighted = highlightCommands(transcript, style)
        assertEquals(transcript, highlighted.text)
        val spans = highlighted.spanStyles.map { transcript.substring(it.start, it.end) }
        assertEquals(listOf(">apri la cassetta", ">nord"), spans)
    }

    @Test
    fun `i comandi si ritrovano nel testo della partita`() {
        assertEquals(listOf("apri la cassetta", "nord"), playerCommands(transcript))
    }

    @Test
    fun `un testo senza comandi non ne ha`() {
        assertEquals(emptyList(), playerCommands("Benvenuto\n>"))
    }
}
