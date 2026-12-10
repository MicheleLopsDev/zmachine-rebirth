package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameStatus
import io.github.michelelopsdev.zmachinerebirth.contentpack.ImportResult
import io.github.michelelopsdev.zmachinerebirth.contentpack.importGame

@Composable
fun LibraryScreen(
    library: GameLibrary,
    text: UiText,
    palette: Palette,
    pickFile: (onPicked: (ByteArray) -> Unit) -> Unit,
    onPlay: (gameId: String) -> Unit,
    onSettings: () -> Unit,
) {
    val uiStyle = TextStyle(color = palette.text)
    var entries by remember { mutableStateOf(library.list()) }
    var message by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        BasicText(text.appTitle, style = TextStyle(color = palette.text, fontSize = 24.sp))
        Spacer(Modifier.height(16.dp))

        if (entries.isEmpty()) {
            BasicText(text.libraryEmpty, style = uiStyle)
        }
        for (entry in entries) {
            val isReady = entry.status == GameStatus.READY
            val label = if (isReady) entry.game.title else "${entry.game.title} (${text.needsReimport})"
            BasicText(
                text = label,
                style = TextStyle(color = palette.text, fontSize = 18.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isReady) { onPlay(entry.game.id) }
                    .padding(vertical = 12.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
        SimpleButton(text.importGame, palette) {
            pickFile { file ->
                // Il controllo bloccante: si installa solo un gioco che ha passato tutte le verifiche.
                when (val result = importGame(file)) {
                    is ImportResult.Valid -> {
                        library.install(result)
                        entries = library.list()
                        message = "${text.importDone}: ${result.game.title}"
                    }
                    is ImportResult.Rejected -> message = text.rejectMessage(result.reason)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        SimpleButton(text.importTranslation, palette) {
            pickFile { file ->
                val catalog = library.installTranslation(file)
                message = if (catalog != null) "${text.translationDone}: ${catalog.language}" else text.translationRejected
            }
        }
        Spacer(Modifier.height(8.dp))
        SimpleButton(text.settings, palette, onClick = onSettings)
        Spacer(Modifier.height(8.dp))
        BasicText(message, style = uiStyle)
    }
}
