package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import io.github.michelelopsdev.zmachinerebirth.contentpack.AvailablePack
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.InstalledGame
import io.github.michelelopsdev.zmachinerebirth.contentpack.StringCatalog
import io.github.michelelopsdev.zmachinerebirth.contentpack.downloadFile
import io.github.michelelopsdev.zmachinerebirth.contentpack.installDownloadedPack
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadTranslationSource
import io.github.michelelopsdev.zmachinerebirth.contentpack.packsFor
import io.github.michelelopsdev.zmachinerebirth.contentpack.parseTranslationIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameStatus
import io.github.michelelopsdev.zmachinerebirth.contentpack.ImportResult
import io.github.michelelopsdev.zmachinerebirth.contentpack.importGame

@Composable
fun LibraryScreen(
    library: GameLibrary,
    language: String,
    text: UiText,
    palette: Palette,
    pickFile: (onPicked: (ByteArray) -> Unit) -> Unit,
    onPlay: (gameId: String) -> Unit,
    onSettings: () -> Unit,
) {
    val uiStyle = TextStyle(color = palette.text)
    var entries by remember { mutableStateOf(library.list()) }
    var message by remember { mutableStateOf("") }
    var isShowingPacks by remember { mutableStateOf(false) }
    // Si ricalcola dopo ogni importazione o rimozione, come entries.
    var translatedIds by remember { mutableStateOf(entries.map { it.game.id }.filter { library.hasTranslation(it, language) }) }

    fun refresh() {
        entries = library.list()
        translatedIds = entries.map { it.game.id }.filter { library.hasTranslation(it, language) }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        // Il titolo usa un carattere da terminale, come i computer su cui si giocava Zork.
        val titleStyle = TextStyle(
            color = palette.text,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = gameFontFamily("ibm-plex-mono"),
        )
        BasicText(text.appTitle, style = titleStyle)
        Spacer(Modifier.height(16.dp))

        if (entries.isEmpty()) {
            BasicText(text.libraryEmpty, style = uiStyle)
        }
        // Ogni gioco è in una cornice con il bordo del colore dei comandi, così si vede che si può toccare.
        for (entry in entries) {
            val isReady = entry.status == GameStatus.READY
            val label = if (isReady) entry.game.title else "${entry.game.title} (${text.needsReimport})"
            BasicText(
                text = label,
                style = TextStyle(color = palette.text, fontSize = 18.sp),
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .fillMaxWidth()
                    .border(1.dp, if (isReady) palette.command else palette.border)
                    .clickable(enabled = isReady) { onPlay(entry.game.id) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            // Una traduzione amatoriale si può togliere: il gioco resta e torna in inglese.
            if (entry.game.id in translatedIds) {
                SimpleButton(text.removeTranslation, palette) {
                    library.removeTranslation(entry.game.id, language)
                    refresh()
                    message = "${text.translationRemoved}: ${entry.game.title}"
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        SimpleButton(text.importGame, palette) {
            pickFile { file ->
                // Il controllo bloccante: si installa solo un gioco che ha passato tutte le verifiche.
                when (val result = importGame(file)) {
                    is ImportResult.Valid -> {
                        library.install(result)
                        refresh()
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
                refresh()
                message = if (catalog != null) "${text.translationDone}: ${catalog.language}" else text.translationRejected
            }
        }
        Spacer(Modifier.height(8.dp))
        SimpleButton(text.availableTranslations, palette) { isShowingPacks = !isShowingPacks }
        if (isShowingPacks) {
            AvailablePacks(library, text, palette) { catalog, title ->
                refresh()
                message = if (catalog != null) "${text.translationDone}: $title" else text.downloadFailed
            }
        }
        Spacer(Modifier.height(4.dp))
        BasicText(text.translationsWhere, style = TextStyle(color = palette.text, fontSize = 13.sp))
        Spacer(Modifier.height(8.dp))
        SimpleButton(text.settings, palette, onClick = onSettings)
        Spacer(Modifier.height(8.dp))
        BasicText(message, style = uiStyle)
    }
}

// Le traduzioni pubblicate per i giochi installati, lette dall'indice del repository delle traduzioni.
// Rete e scaricamento girano fuori dal thread dell'interfaccia (Dispatchers.IO).
@Composable
private fun AvailablePacks(
    library: GameLibrary,
    text: UiText,
    palette: Palette,
    onInstalled: (catalog: StringCatalog?, title: String) -> Unit,
) {
    val uiStyle = TextStyle(color = palette.text)
    val scope = rememberCoroutineScope()
    // null mentre si scarica l'indice.
    var packs by remember { mutableStateOf<List<Pair<InstalledGame, AvailablePack>>?>(null) }
    var isIndexMissing by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf<AvailablePack?>(null) }

    LaunchedEffect(Unit) {
        val index = withContext(Dispatchers.IO) { downloadFile(loadTranslationSource().indexUrl) }
        isIndexMissing = index == null
        packs = index?.let { packsFor(parseTranslationIndex(it.decodeToString()), library.list().map { entry -> entry.game }) }.orEmpty()
    }

    Spacer(Modifier.height(8.dp))
    val found = packs
    when {
        found == null -> BasicText(text.loadingTranslations, style = uiStyle)
        isIndexMissing -> BasicText(text.downloadFailed, style = uiStyle)
        found.isEmpty() -> BasicText(text.noTranslations, style = uiStyle)
    }
    for ((game, pack) in found.orEmpty()) {
        val label = "${game.title} — ${pack.languageName} (v${pack.version})"
        SimpleButton(if (downloading == pack) "${text.downloading} $label" else label, palette) {
            if (downloading != null) return@SimpleButton
            downloading = pack
            scope.launch {
                val catalog = withContext(Dispatchers.IO) {
                    downloadFile(pack.url)?.let { library.installDownloadedPack(pack, it) }
                }
                downloading = null
                onInstalled(catalog, label)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

