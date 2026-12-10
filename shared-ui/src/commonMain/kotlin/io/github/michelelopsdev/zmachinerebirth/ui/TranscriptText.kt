package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import io.github.michelelopsdev.zmachinerebirth.engine.OBJECT_END
import io.github.michelelopsdev.zmachinerebirth.engine.OBJECT_START
import io.github.michelelopsdev.zmachinerebirth.engine.OBJECT_WORD

// Nel testo della partita una riga del giocatore inizia con il prompt ">" seguito dal comando.
// Il ">" da solo in fondo è il prompt che aspetta il prossimo comando.
private fun isPlayerCommand(line: String) = line.startsWith(">") && line.length > 1

// Le righe della mappa iniziano con questo segno (un carattere ad uso privato, invisibile):
// si scrivono sempre in carattere monospaziato, altrimenti le colonne non si allineano.
const val MAP_LINE = ''

// Il testo come si vede: comandi del giocatore evidenziati, oggetti con il loro stile e senza i marcatori.
// Con onObject gli oggetti si possono toccare: si riceve la parola da scrivere nel campo.
fun gameText(
    transcript: String,
    commandStyle: SpanStyle,
    objectStyle: SpanStyle,
    mapStyle: SpanStyle = SpanStyle(),
    onObject: ((word: String) -> Unit)? = null,
): AnnotatedString = buildAnnotatedString {
    transcript.split("\n").forEachIndexed { index, line ->
        if (index > 0) append("\n")
        if (isPlayerCommand(line)) {
            withStyle(commandStyle) { append(line) }
        } else if (line.startsWith(MAP_LINE)) {
            withStyle(mapStyle) { append(line.drop(1)) }
        } else {
            appendWithObjects(line, objectStyle, onObject)
        }
    }
}

private fun AnnotatedString.Builder.appendWithObjects(
    line: String,
    objectStyle: SpanStyle,
    onObject: ((word: String) -> Unit)?,
) {
    var index = 0
    while (index < line.length) {
        val start = line.indexOf(OBJECT_START, index)
        val separator = line.indexOf(OBJECT_WORD, start + 1)
        val end = line.indexOf(OBJECT_END, start + 1)
        if (start == -1 || separator == -1 || end < separator) {
            append(line.substring(index))
            return
        }
        append(line.substring(index, start))
        val shown = line.substring(start + 1, separator)
        val word = line.substring(separator + 1, end)
        if (onObject == null) {
            withStyle(objectStyle) { append(shown) }
        } else {
            val link = LinkAnnotation.Clickable(word, TextLinkStyles(objectStyle)) { onObject(word) }
            withLink(link) { append(shown) }
        }
        index = end + 1
    }
}

// I comandi già scritti, per ritrovarli con "↑" anche dopo aver riaperto una partita.
fun playerCommands(transcript: String): List<String> =
    transcript.split("\n").filter { isPlayerCommand(it) }.map { it.removePrefix(">").trim() }.filter { it.isNotEmpty() }

// Un oggetto nominato nel testo: come si vede e la parola da scrivere nel campo.
data class MentionedObject(val shown: String, val word: String)

// Gli oggetti colorati nelle ultime risposte del gioco, dal più recente, senza doppioni
// (docs/32-accordo-e-scelta-oggetti.md). Servono per completare "apri " con un tocco.
fun recentObjects(transcript: String, answers: Int = 3, limit: Int = 12): List<MentionedObject> {
    // Ogni risposta inizia dopo il prompt ">"; l'ultimo pezzo è il prompt che aspetta.
    val recent = transcript.split("\n>").takeLast(answers + 1).joinToString("\n")
    val found = mutableListOf<MentionedObject>()
    var index = 0
    while (true) {
        val start = recent.indexOf(OBJECT_START, index)
        if (start == -1) break
        val separator = recent.indexOf(OBJECT_WORD, start + 1)
        val end = recent.indexOf(OBJECT_END, start + 1)
        if (separator == -1 || end == -1 || separator > end) break
        found.add(MentionedObject(recent.substring(start + 1, separator), recent.substring(separator + 1, end)))
        index = end + 1
    }
    return found.asReversed().distinctBy { it.word }.take(limit)
}

// La parte di trascrizione già "scritta" mentre il testo compare a poco a poco (docs/34-scrittura-animata.md).
// Un oggetto non si spezza: se il taglio cade dentro i suoi marcatori, l'oggetto si vede intero.
fun writtenPart(transcript: String, length: Int): String {
    if (length >= transcript.length) return transcript
    val start = transcript.lastIndexOf(OBJECT_START, length - 1)
    val end = if (start == -1) -1 else transcript.indexOf(OBJECT_END, start)
    val cut = if (start != -1 && end >= length) end + 1 else length
    return transcript.substring(0, cut.coerceAtLeast(0))
}

// Quanto dura la scrittura di una risposta: 15 millisecondi a carattere, al massimo un secondo.
fun writingMillis(characters: Int): Long = (characters * 15L).coerceAtMost(1000L)

