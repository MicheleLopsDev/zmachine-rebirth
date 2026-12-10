package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Il pannello che si apre con "+": rosa dei venti, su e giù, comandi comuni.
// I pulsanti usano il carattere di sistema, perché non tutti i caratteri del gioco hanno le frecce.
@Composable
fun QuickCommandsPanel(commands: QuickCommands, palette: Palette, onCommand: (QuickCommand) -> Unit) {
    val style = TextStyle(color = palette.text, fontSize = 15.sp, textAlign = TextAlign.Center)
    // Le frecce del carattere di sistema sono piccole: le direzioni hanno un testo più grande.
    val directionStyle = style.copy(fontSize = 18.sp)
    val padding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    val spacing = Arrangement.spacedBy(6.dp)

    // Con la tastiera aperta lo spazio è poco: il pannello ha un'altezza massima e scorre.
    Column(
        verticalArrangement = spacing,
        modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState()).padding(vertical = 6.dp),
    ) {
        for (row in commands.directions.chunked(3)) {
            Row(horizontalArrangement = spacing) {
                for (command in row) {
                    SimpleButton(command.label, palette, Modifier.weight(1f), style = directionStyle, padding = padding) {
                        onCommand(command)
                    }
                }
            }
        }
        Row(horizontalArrangement = spacing) {
            for (command in commands.vertical) {
                SimpleButton(command.label, palette, Modifier.weight(1f), style = directionStyle, padding = padding) {
                    onCommand(command)
                }
            }
        }
        FlowRow(horizontalArrangement = spacing, verticalArrangement = spacing, modifier = Modifier.fillMaxWidth()) {
            for (command in commands.commands) {
                SimpleButton(command.label, palette, style = style, padding = padding) { onCommand(command) }
            }
        }
    }
}
