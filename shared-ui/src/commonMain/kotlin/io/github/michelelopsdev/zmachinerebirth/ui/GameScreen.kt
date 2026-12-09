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
import io.github.michelelopsdev.zmachinerebirth.engine.RunState
import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine

private val gameTextStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp)

@Composable
fun GameScreen(story: ByteArray, text: UiText, onBack: () -> Unit) {
    val machine = remember { ZMachine(story) }
    // La prima chiamata a run() porta il gioco fino alla prima richiesta di comando.
    var transcript by remember { mutableStateOf(machine.run().let { machine.takeOutput() }) }
    var statusLine by remember { mutableStateOf(machine.statusLine()) }
    var finished by remember { mutableStateOf(false) }
    var command by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    fun send() {
        if (finished) return
        machine.provideInput(command)
        val state = machine.run()
        transcript += command + "\n" + machine.takeOutput()
        if (state == RunState.FINISHED) {
            finished = true
            transcript += "\n" + text.gameOver
        }
        statusLine = machine.statusLine()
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
