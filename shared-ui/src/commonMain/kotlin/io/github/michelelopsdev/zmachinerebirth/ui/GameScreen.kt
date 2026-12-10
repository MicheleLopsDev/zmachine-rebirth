package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameHelp
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameMap
import io.github.michelelopsdev.zmachinerebirth.contentpack.MapLabels
import io.github.michelelopsdev.zmachinerebirth.contentpack.drawMap
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadSupportedGames
import io.github.michelelopsdev.zmachinerebirth.contentpack.SaveStore
import io.github.michelelopsdev.zmachinerebirth.engine.RunState
import io.github.michelelopsdev.zmachinerebirth.engine.Translation
import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine
import kotlinx.coroutines.delay

// Una partita: si riprende dal salvataggio automatico se c'è, e se ne scrive uno nuovo dopo ogni comando,
// così chiudere l'app (o farla chiudere da Android) non fa perdere nulla.
@Composable
fun GameScreen(
    gameId: String,
    story: ByteArray,
    translation: Translation?,
    help: GameHelp?,
    quickCommands: QuickCommands,
    saves: SaveStore,
    text: UiText,
    settings: ReadingSettings,
    palette: Palette,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    playSound: (GameSound) -> Unit = {},
) {
    val machine = remember {
        ZMachine(story).apply {
            this.translation = translation
            markObjectNames = true
            directObjectVariable = loadSupportedGames().find { it.id == gameId }?.directObjectVariable
            onSave = { data -> saves.save(gameId, data); true }
            onRestore = { saves.load(gameId) }
        }
    }
    var transcript by remember { mutableStateOf(startOrResume(machine, saves, gameId)) }
    val history = remember { CommandHistory(playerCommands(transcript)) }
    var statusLine by remember { mutableStateOf(machine.statusLine()) }
    // Nelle partite iniziate prima della mappa si parte dalla stanza attuale.
    var gameMap by remember { mutableStateOf((saves.readMap(gameId) ?: GameMap()).visit(machine.currentRoom())) }
    val mapLabels = MapLabels(text.mapUp, text.mapDown, text.mapInside, text.mapOutside)
    var finished by remember { mutableStateOf(false) }
    // TextFieldValue e non String: con "↑" il cursore va in fondo al comando ritrovato.
    var field by remember { mutableStateOf(TextFieldValue("")) }
    var showQuickCommands by remember { mutableStateOf(false) }
    // Quanti caratteri della trascrizione si vedono, e se si sta aspettando che compaia una risposta.
    var shownLength by remember { mutableStateOf(transcript.length) }
    var isAnswering by remember { mutableStateOf(false) }
    // Dopo un comando con i puntini ("Apri…"), gli oggetti nominati di recente da toccare.
    var objectChoices by remember { mutableStateOf(emptyList<MentionedObject>()) }
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()
    val gameStyle = gameTextStyle(settings, palette)
    val commandStyle = SpanStyle(color = palette.command, fontWeight = FontWeight.Bold)
    val objectStyle = SpanStyle(color = palette.objectName, fontStyle = FontStyle.Italic)
    val mapStyle = SpanStyle(fontFamily = gameFontFamily("jetbrains-mono"))

    fun send(command: String = field.text) {
        if (finished) return
        field = TextFieldValue("")
        objectChoices = emptyList()
        history.add(command)
        // Il campanellino del comando; quello della risposta suona quando il testo ha finito di comparire.
        if (settings.sounds) playSound(GameSound.COMMAND)
        isAnswering = true
        // La guida la mostra l'app: il gioco non vede il comando e non conta una mossa.
        if (help != null && help.isHelpCommand(command)) {
            transcript += command + "\n" + help.text() + "\n>"
            return
        }
        // Anche la mappa la disegna l'app, come la guida.
        if (isMapCommand(command, text.mapCommand)) {
            val lines = drawMap(gameMap, machine.currentRoom(), { machine.roomName(it) }, mapLabels)
            transcript += command + "\n" + lines.joinToString("\n") { "$MAP_LINE$it" } + "\n\n>"
            return
        }
        try {
            val from = machine.currentRoom()
            machine.provideInput(command)
            val state = machine.run()
            transcript += command + "\n" + machine.takeOutput()
            // Se la stanza è cambiata con una direzione, il passaggio va sulla mappa.
            val englishCommand = translation?.commands?.toEnglish(command) ?: command
            gameMap = gameMap.record(from, englishCommand, machine.currentRoom())
            if (state == RunState.FINISHED) {
                finished = true
                transcript += "\n" + text.gameOver
                saves.deleteAutosave(gameId)
            } else {
                machine.autosave()?.let { saves.writeAutosave(gameId, it, transcript) }
                saves.writeMap(gameId, gameMap)
            }
            statusLine = machine.statusLine()
        } catch (exception: Exception) {
            // Un errore dell'interprete non deve chiudere l'app: si mostra e si può tornare alla libreria.
            finished = true
            transcript += "\n[${text.engineError}: ${exception.message}]"
        }
    }

    // Un pulsante del pannello "+" fa come chi scrive: il comando completo parte subito,
    // quello senza oggetto resta nel campo e sopra compaiono gli oggetti nominati di recente;
    // se non ce ne sono si apre la tastiera.
    fun useQuickCommand(quickCommand: QuickCommand) {
        // Dopo un tocco il pannello si chiude: occupa molto schermo e nasconde la risposta del gioco.
        showQuickCommands = false
        if (quickCommand.needsObject) {
            field = TextFieldValue(quickCommand.text, TextRange(quickCommand.text.length))
            objectChoices = recentObjects(transcript)
            if (objectChoices.isEmpty()) focusRequester.requestFocus()
        } else {
            send(quickCommand.text)
        }
    }

    // Toccando un oggetto la sua parola va in fondo al campo: "prendi " diventa "prendi lanterna".
    fun useObject(word: String) {
        val current = field.text.trimEnd()
        val newText = if (current.isEmpty()) word else "$current $word"
        field = TextFieldValue(newText, TextRange(newText.length))
        focusRequester.requestFocus()
    }

    // Il testo della risposta compare a poco a poco; all'avvio e senza "Testo animato" si vede subito tutto.
    LaunchedEffect(transcript) {
        if (!isAnswering) {
            shownLength = transcript.length
            return@LaunchedEffect
        }
        if (settings.animatedText) {
            val from = shownLength
            val duration = writingMillis(transcript.length - from)
            val startTime = withFrameMillis { it }
            while (shownLength < transcript.length) {
                val elapsed = withFrameMillis { it } - startTime
                val progress = if (duration == 0L) 1f else (elapsed.toFloat() / duration).coerceAtMost(1f)
                shownLength = maxOf(shownLength, from + ((transcript.length - from) * progress).toInt())
            }
        } else {
            // Senza animazione la risposta compare subito, e il suo campanellino aspetta quello del comando.
            delay(ANSWER_SOUND_DELAY_MILLIS)
            shownLength = transcript.length
        }
        isAnswering = false
        if (settings.sounds) playSound(GameSound.ANSWER)
    }
    val isWriting = shownLength < transcript.length

    val written = writtenPart(transcript, shownLength)
    val shownTranscript = remember(written, commandStyle, objectStyle, mapStyle) {
        gameText(written, commandStyle, objectStyle, mapStyle, onObject = { useObject(it) })
    }

    // Quando arriva nuovo testo, o lo spazio si riduce (pannello +, tastiera), si scorre in fondo come in un terminale.
    // Lo scorrimento è immediato: il testo che compare a poco a poco rende già il movimento morbido.
    LaunchedEffect(Unit) {
        snapshotFlow { scrollState.maxValue }.collect { scrollState.scrollTo(it) }
    }

    // Mentre si gioca lo schermo resta acceso: si legge e si pensa senza toccare il telefono.
    Column(modifier = Modifier.keepScreenOn().padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SimpleButton(text.back, palette, onClick = onBack)
            Spacer(Modifier.width(8.dp))
            SimpleButton(text.settings, palette, onClick = onSettings)
        }
        BasicText(
            statusLine,
            style = gameStyle,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).background(palette.statusBar).padding(6.dp),
        )
        // Tenendo premuto si può selezionare e copiare il testo.
        // Mentre scrive, un tocco sul testo lo fa comparire tutto subito.
        SelectionContainer(
            modifier = Modifier.weight(1f).fillMaxWidth().pointerInput(isWriting) {
                if (isWriting) detectTapGestures { shownLength = transcript.length }
            },
        ) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(scrollState).padding(vertical = 8.dp)) {
                BasicText(text = shownTranscript, style = gameStyle, modifier = Modifier.fillMaxWidth())
                if (isWriting) MagicDots(palette, gameStyle)
            }
        }
        if (finished) {
            SimpleButton(text.newGame, palette) {
                saves.deleteAutosave(gameId)
                onBack()
            }
        } else {
            if (showQuickCommands) {
                QuickCommandsPanel(quickCommands, palette, onCommand = { useQuickCommand(it) })
            }
            // Un tocco completa il comando con l'oggetto e lo invia.
            if (objectChoices.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp),
                ) {
                    for (choice in objectChoices) {
                        SimpleButton(choice.shown, palette) { send("${field.text.trimEnd()} ${choice.word}") }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                SimpleButton(if (showQuickCommands) text.closeQuickCommands else text.openQuickCommands, palette) {
                    showQuickCommands = !showQuickCommands
                }
                Spacer(Modifier.width(8.dp))
                // Niente correzione automatica né maiuscola iniziale: la tastiera non deve cambiare i comandi.
                BasicTextField(
                    value = field,
                    onValueChange = {
                        field = it
                        if (it.text.isBlank()) objectChoices = emptyList()
                    },
                    singleLine = true,
                    textStyle = gameStyle,
                    cursorBrush = SolidColor(palette.text),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    // Con una tastiera vera (PC o tastiera collegata al telefono): Invio manda, le frecce ripescano i comandi.
                    modifier = Modifier.weight(1f).focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            val found = when (event.key) {
                                Key.Enter, Key.NumPadEnter -> { send(); return@onPreviewKeyEvent true }
                                Key.DirectionUp -> history.previous()
                                Key.DirectionDown -> history.next()
                                else -> return@onPreviewKeyEvent false
                            }
                            found?.let { field = TextFieldValue(it, TextRange(it.length)) }
                            true
                        }
                        .border(1.dp, palette.border).padding(10.dp),
                )
                Spacer(Modifier.width(8.dp))
                SimpleButton(text.previousCommand, palette) {
                    history.previous()?.let { field = TextFieldValue(it, TextRange(it.length)) }
                }
                Spacer(Modifier.width(8.dp))
                SimpleButton(text.send, palette) { send() }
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

// "mappa" nella lingua dell'interfaccia, oppure "map".
fun isMapCommand(command: String, mapCommand: String): Boolean {
    val word = command.trim().lowercase()
    return word == mapCommand || word == "map"
}
