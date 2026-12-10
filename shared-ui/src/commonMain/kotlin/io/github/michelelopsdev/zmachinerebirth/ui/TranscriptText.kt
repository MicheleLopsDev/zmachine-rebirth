package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

// Nel testo della partita una riga del giocatore inizia con il prompt ">" seguito dal comando.
// Il ">" da solo in fondo è il prompt che aspetta il prossimo comando.
private fun isPlayerCommand(line: String) = line.startsWith(">") && line.length > 1

fun highlightCommands(transcript: String, commandStyle: SpanStyle): AnnotatedString = buildAnnotatedString {
    transcript.split("\n").forEachIndexed { index, line ->
        if (index > 0) append("\n")
        if (isPlayerCommand(line)) withStyle(commandStyle) { append(line) } else append(line)
    }
}

// I comandi già scritti, per ritrovarli con "↑" anche dopo aver riaperto una partita.
fun playerCommands(transcript: String): List<String> =
    transcript.split("\n").filter { isPlayerCommand(it) }.map { it.removePrefix(">").trim() }.filter { it.isNotEmpty() }
