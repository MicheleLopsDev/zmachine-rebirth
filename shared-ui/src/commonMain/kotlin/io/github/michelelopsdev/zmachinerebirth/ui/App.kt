package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameStatus
import io.github.michelelopsdev.zmachinerebirth.contentpack.SaveStore
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadGameHelp
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadTranslation
import io.github.michelelopsdev.zmachinerebirth.contentpack.readBundledTranslation
import io.github.michelelopsdev.zmachinerebirth.contentpack.readSettings
import io.github.michelelopsdev.zmachinerebirth.contentpack.writeSettings

private const val LAST_GAME_KEY = "lastGameId"

// La lingua dell'interfaccia è anche quella del gioco, se la sua traduzione è installata.
private const val LANGUAGE = "it"

// Le schermate che si aprono sopra la libreria o la partita.
private enum class Overlay { NONE, SETTINGS, ABOUT }

// La piattaforma passa la sua cartella privata, la versione dell'app e il modo di scegliere un file;
// il resto è uguale su Android e PC. pickFile riceve la funzione da chiamare con il contenuto del file scelto.
// onDarkThemeChanged dice alla piattaforma se il tema è scuro, per il colore delle barre di sistema.
@Composable
fun App(
    privateFolder: String,
    appVersion: String,
    pickFile: (onPicked: (ByteArray) -> Unit) -> Unit,
    onDarkThemeChanged: (isDark: Boolean) -> Unit = {},
) {
    val text = remember { loadUiText(LANGUAGE) }
    val themes = remember { loadThemes() }
    val fonts = remember { loadFonts() }
    val library = remember { GameLibrary(privateFolder) }
    val saves = remember { SaveStore(privateFolder) }
    val settingsPath = "$privateFolder/settings.properties"
    // Se all'ultima chiusura si stava giocando, si riapre subito quella partita.
    var playingGameId by remember { mutableStateOf(lastPlayedGame(library, settingsPath)) }
    var settings by remember { mutableStateOf(readingSettingsFrom(readSettings(settingsPath))) }
    var overlay by remember { mutableStateOf(Overlay.NONE) }

    val isDark = when (settings.theme) {
        ThemeChoice.SYSTEM -> isSystemInDarkTheme()
        ThemeChoice.LIGHT -> false
        ThemeChoice.DARK -> true
    }
    val palette = themes.palette(isDark, if (isDark) settings.textColorDark else settings.textColorLight)
    LaunchedEffect(isDark) { onDarkThemeChanged(isDark) }

    fun openGame(gameId: String?) {
        playingGameId = gameId
        val saved = readSettings(settingsPath).toMutableMap()
        if (gameId == null) saved.remove(LAST_GAME_KEY) else saved[LAST_GAME_KEY] = gameId
        writeSettings(settingsPath, saved)
    }

    fun changeSettings(newSettings: ReadingSettings) {
        settings = newSettings
        writeSettings(settingsPath, readSettings(settingsPath) + newSettings.toSettingsMap())
    }

    Box(modifier = Modifier.fillMaxSize().background(palette.background).safeDrawingPadding()) {
        val gameId = playingGameId
        val story = remember(gameId) { gameId?.let { library.readStory(it) } }
        when {
            overlay == Overlay.SETTINGS -> SettingsScreen(
                settings, themes, fonts, palette, text,
                onChange = { changeSettings(it) },
                onAbout = { overlay = Overlay.ABOUT },
                onResetAll = {
                    library.removeAll()
                    saves.deleteAll()
                    openGame(null)
                    overlay = Overlay.NONE
                },
                onBack = { overlay = Overlay.NONE },
            )
            overlay == Overlay.ABOUT -> AboutScreen(appVersion, fonts, palette, text, onBack = { overlay = Overlay.SETTINGS })
            // Tornando dalle impostazioni la partita si riprende dal salvataggio automatico, come riaprendo l'app.
            gameId == null || story == null -> LibraryScreen(
                library, text, palette, pickFile,
                onPlay = { openGame(it) },
                onSettings = { overlay = Overlay.SETTINGS },
            )
            else -> key(gameId) {
                // Una traduzione importata dal giocatore vince su quella dentro l'app.
                val translation = remember {
                    val installed = library.list().firstOrNull { it.game.id == gameId }?.game
                    val catalog = library.readTranslation(gameId, LANGUAGE)
                        ?: installed?.let { readBundledTranslation(it, LANGUAGE) }
                    catalog?.let { loadTranslation(it) }
                }
                // Senza traduzione si gioca in inglese, quindi anche la guida è in inglese.
                val help = remember { loadGameHelp(gameId, translation?.language ?: "en") }
                val quickCommands = remember { loadQuickCommands(translation?.language ?: "en") }
                GameScreen(
                    gameId, story, translation, help, quickCommands, saves, text, settings, palette,
                    onBack = { openGame(null) },
                    onSettings = { overlay = Overlay.SETTINGS },
                )
            }
        }
    }
}

private fun lastPlayedGame(library: GameLibrary, settingsPath: String): String? {
    val gameId = readSettings(settingsPath)[LAST_GAME_KEY] ?: return null
    val isReady = library.list().any { it.game.id == gameId && it.status == GameStatus.READY }
    return if (isReady) gameId else null
}
