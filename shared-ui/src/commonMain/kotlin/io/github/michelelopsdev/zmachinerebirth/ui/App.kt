package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameStatus
import io.github.michelelopsdev.zmachinerebirth.contentpack.SaveStore
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadGameHelp
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadTranslation
import io.github.michelelopsdev.zmachinerebirth.contentpack.readSettings
import io.github.michelelopsdev.zmachinerebirth.contentpack.writeSettings

private const val LAST_GAME_KEY = "lastGameId"

// La lingua dell'interfaccia è anche quella del gioco, se la sua traduzione è installata.
private const val LANGUAGE = "it"

// La piattaforma passa la sua cartella privata e il modo di scegliere un file; il resto è uguale su Android e PC.
// pickFile riceve la funzione da chiamare con il contenuto del file scelto.
@Composable
fun App(privateFolder: String, pickFile: (onPicked: (ByteArray) -> Unit) -> Unit) {
    val text = remember { loadUiText(LANGUAGE) }
    val library = remember { GameLibrary(privateFolder) }
    val saves = remember { SaveStore(privateFolder) }
    val settingsPath = "$privateFolder/settings.properties"
    // Se all'ultima chiusura si stava giocando, si riapre subito quella partita.
    var playingGameId by remember { mutableStateOf(lastPlayedGame(library, settingsPath)) }

    fun openGame(gameId: String?) {
        playingGameId = gameId
        val settings = readSettings(settingsPath).toMutableMap()
        if (gameId == null) settings.remove(LAST_GAME_KEY) else settings[LAST_GAME_KEY] = gameId
        writeSettings(settingsPath, settings)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White).safeDrawingPadding()) {
        val gameId = playingGameId
        val story = gameId?.let { library.readStory(it) }
        if (gameId == null || story == null) {
            LibraryScreen(library, text, pickFile, onPlay = { openGame(it) })
        } else {
            key(gameId) {
                val translation = remember { library.readTranslation(gameId, LANGUAGE)?.let { loadTranslation(it) } }
                // Senza traduzione si gioca in inglese, quindi anche la guida è in inglese.
                val help = remember { loadGameHelp(gameId, translation?.language ?: "en") }
                GameScreen(gameId, story, translation, help, saves, text, onBack = { openGame(null) })
            }
        }
    }
}

private fun lastPlayedGame(library: GameLibrary, settingsPath: String): String? {
    val gameId = readSettings(settingsPath)[LAST_GAME_KEY] ?: return null
    val isReady = library.list().any { it.game.id == gameId && it.status == GameStatus.READY }
    return if (isReady) gameId else null
}
