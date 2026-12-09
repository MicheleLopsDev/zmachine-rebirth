package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameHelp
import io.github.michelelopsdev.zmachinerebirth.contentpack.SaveStore
import io.github.michelelopsdev.zmachinerebirth.engine.RunState
import io.github.michelelopsdev.zmachinerebirth.engine.Translation
import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine

private val gameTextStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp)

// Una partita: si riprende dal salvataggio automatico se c'è, e se ne scrive uno nuovo dopo ogni comando,
// così chiudere l'app (o farla chiudere da Android) non fa perdere nulla.
@Composable
fun GameScreen(
    gameId: String,
    story: ByteArray,
    translation: Translation?,
    help: GameHelp?,
    saves: SaveStore,
    text: UiText,
    onBack: () -> Unit,
) {
    val machine = remember {
        ZMachine(story).apply {
            this.translation = translation
            onSave = { data -> saves.save(gameId, data); true }
            onRestore = { saves.load(gameId) }
        }
    }
    var transcript by remember { mutableStateOf(startOrResume(machine, saves, gameId)) }
    var statusLine by remember { mutableStateOf(machine.statusLine()) }
    var finished by remember { mutableStateOf(false) }
    var command by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    fun send() {
        if (finished) return
        // La guida la mostra l'app: il gioco non vede il comando e non conta una mossa.
        if (help != null && help.isHelpCommand(command)) {
            transcript += command + "\n" + help.text() + "\n>"
            command = ""
            return
        }
        try {
            machine.provideInput(command)
            val state = machine.run()
            transcript += command + "\n" + machine.takeOutput()
            if (state == RunState.FINISHED) {
                finished = true
                transcript += "\n" + text.gameOver
                saves.deleteAutosave(gameId)
            } else {
                machine.autosave()?.let { saves.writeAutosave(gameId, it, transcript) }
            }
            statusLine = machine.statusLine()
        } catch (exception: Exception) {
            // Un errore dell'interprete non deve chiudere l'app: si mostra e si può tornare alla libreria.
            finished = true
            transcript += "\n[${text.engineError}: ${exception.message}]"
        }
        command = ""
    }

    // Ogni volta che arriva nuovo testo si scorre in fondo, come in un terminale.
    LaunchedEffect(transcript) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(modifier = Modifier.padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SimpleButton(text.back, onClick = onBack)
            Spacer(Modifier.width(8.dp))
            BasicText(statusLine, style = gameTextStyle)
        }
        BasicText(
            text = transcript,
            style = gameTextStyle,
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState).padding(vertical = 8.dp),
        )
        if (finished) {
            SimpleButton(text.newGame) {
                saves.deleteAutosave(gameId)
                onBack()
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = command,
                    onValueChange = { command = it },
                    singleLine = true,
                    textStyle = gameTextStyle,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    modifier = Modifier.weight(1f).border(1.dp, Color.Gray).padding(10.dp),
                )
                Spacer(Modifier.width(8.dp))
                SimpleButton(text.send) { send() }
            }
        }
    }
}

// Con un salvataggio automatico valido si torna al punto lasciato e si rivede il testo di allora;
// altrimenti la partita parte dall'inizio.
private fun startOrResume(machine: ZMachine, saves: SaveStore, gameId: String): String {
    val autosave = saves.readAutosave(gameId)
    if (autosave != null && machine.resume(autosave.state)) {
        machine.run()
        machine.takeOutput()
        return autosave.transcript
    }
    machine.run()
    return machine.takeOutput()
}
