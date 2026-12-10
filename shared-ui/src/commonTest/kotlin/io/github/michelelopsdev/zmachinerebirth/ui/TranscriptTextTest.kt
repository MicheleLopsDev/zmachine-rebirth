package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import io.github.michelelopsdev.zmachinerebirth.engine.markedObject
import kotlin.test.Test
import kotlin.test.assertEquals

class TranscriptTextTest {
    private val transcript = "Ovest della casa\nSei in un campo aperto.\n\n>apri la cassetta\nAprendo la cassetta trovi un volantino.\n\n>nord\nNord della casa\n\n>"
    private val commandStyle = SpanStyle(fontWeight = FontWeight.Bold)
    private val objectStyle = SpanStyle(fontStyle = FontStyle.Italic)

    @Test
    fun `solo le righe del giocatore sono evidenziate`() {
        val shown = gameText(transcript, commandStyle, objectStyle)
        assertEquals(transcript, shown.text)
        val spans = shown.spanStyles.map { transcript.substring(it.start, it.end) }
        assertEquals(listOf(">apri la cassetta", ">nord"), spans)
    }

    @Test
    fun `gli oggetti si vedono senza marcatori e con il loro stile`() {
        val marked = "Qui c'è una ${markedObject("piccola cassetta postale", "cassetta")}."
        val shown = gameText(marked, commandStyle, objectStyle)
        assertEquals("Qui c'è una piccola cassetta postale.", shown.text)
        val span = shown.spanStyles.single()
        assertEquals("piccola cassetta postale", shown.text.substring(span.start, span.end))
        assertEquals(objectStyle, span.item)
    }

    @Test
    fun `toccando un oggetto si riceve la parola per il campo`() {
        val marked = "Un ${markedObject("volantino", "volantino")} e una ${markedObject("lanterna di ottone", "lanterna")}."
        val touched = mutableListOf<String>()
        val shown = gameText(marked, commandStyle, objectStyle, onObject = { touched.add(it) })
        val links = shown.getLinkAnnotations(0, shown.length)
        assertEquals(listOf("volantino", "lanterna di ottone"), links.map { shown.text.substring(it.start, it.end) })
        links.forEach { (it.item as LinkAnnotation.Clickable).linkInteractionListener?.onClick(it.item) }
        assertEquals(listOf("volantino", "lanterna"), touched)
    }

    @Test
    fun `i comandi si ritrovano nel testo della partita`() {
        assertEquals(listOf("apri la cassetta", "nord"), playerCommands(transcript))
    }

    @Test
    fun `un testo senza comandi non ne ha`() {
        assertEquals(emptyList(), playerCommands("Benvenuto\n>"))
    }

    @Test
    fun `gli oggetti recenti vengono dalle ultime risposte, dal più recente`() {
        fun obj(shown: String, word: String) = markedObject(shown, word)
        val transcript = "Inizio con ${obj("spada", "spada")}.\n>a\nUno\n>b\nC'è una ${obj("cassetta", "cassetta")}.\n" +
            ">c\nVedi un ${obj("volantino", "volantino")} e la ${obj("cassetta", "cassetta")}.\n>d\nNiente.\n>"
        val found = recentObjects(transcript)
        assertEquals(listOf("cassetta", "volantino"), found.map { it.word })
    }

    @Test
    fun `il testo scritto a metà non spezza un oggetto`() {
        val transcript = "C'è una " + markedObject("cassetta", "cassetta") + " qui."
        assertEquals("C'è", writtenPart(transcript, 3))
        val inside = transcript.indexOf("cassetta") + 3
        assertEquals("C'è una " + markedObject("cassetta", "cassetta"), writtenPart(transcript, inside))
        assertEquals(transcript, writtenPart(transcript, 1000))
    }

    @Test
    fun `una risposta si scrive in al massimo un secondo`() {
        assertEquals(150L, writingMillis(10))
        assertEquals(1000L, writingMillis(5000))
    }
}
