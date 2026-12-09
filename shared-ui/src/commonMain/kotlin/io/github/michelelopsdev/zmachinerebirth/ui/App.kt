package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary

// La piattaforma passa la libreria e il modo di scegliere un file; il resto è uguale su Android e PC.
// pickFile riceve la funzione da chiamare con il contenuto del file scelto.
@Composable
fun App(library: GameLibrary, pickFile: (onPicked: (ByteArray) -> Unit) -> Unit) {
    val text = remember { loadUiText() }
    var playingGameId by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Color.White).safeDrawingPadding()) {
        val gameId = playingGameId
        if (gameId == null) {
            LibraryScreen(library, text, pickFile, onPlay = { playingGameId = it })
        } else {
            GameScreen(library.readStory(gameId) ?: ByteArray(0), text, onBack = { playingGameId = null })
        }
    }
}
