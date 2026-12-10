package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zmachinerebirth.contentpack.AvailablePack
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameStatus
import io.github.michelelopsdev.zmachinerebirth.contentpack.ImportResult
import io.github.michelelopsdev.zmachinerebirth.contentpack.LibraryEntry
import io.github.michelelopsdev.zmachinerebirth.contentpack.SaveStore
import io.github.michelelopsdev.zmachinerebirth.contentpack.SupportedGame
import io.github.michelelopsdev.zmachinerebirth.contentpack.TranslationIndex
import io.github.michelelopsdev.zmachinerebirth.contentpack.downloadFile
import io.github.michelelopsdev.zmachinerebirth.contentpack.importGame
import io.github.michelelopsdev.zmachinerebirth.contentpack.installDownloadedPack
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadSupportedGames
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadTranslationSource
import io.github.michelelopsdev.zmachinerebirth.contentpack.packsFor
import io.github.michelelopsdev.zmachinerebirth.contentpack.parseTranslationIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// La libreria mostra sempre tutti i giochi supportati (docs/31-libreria-e-lingue.md):
// un gioco non ancora importato è un segnaposto, e toccandolo si sceglie il suo zip.
// Sotto ogni gioco installato si sceglie la lingua tra quelle pubblicate su GitHub.
@Composable
fun LibraryScreen(
    library: GameLibrary,
    saves: SaveStore,
    text: UiText,
    palette: Palette,
    pickFile: (onPicked: (ByteArray) -> Unit) -> Unit,
    onPlay: (gameId: String) -> Unit,
    onSettings: () -> Unit,
) {
    val uiStyle = TextStyle(color = palette.text)
    val supportedGames = remember { loadSupportedGames() }
    var entries by remember { mutableStateOf(library.list()) }
    var message by remember { mutableStateOf("") }
    // L'indice delle traduzioni: null finché non è arrivato; se non si riesce a scaricarlo resta vuoto.
    var index by remember { mutableStateOf<TranslationIndex?>(null) }
    var isIndexMissing by remember { mutableStateOf(false) }
    // Il gioco di cui si sta scegliendo la lingua, e quello che si sta per togliere.
    var choosingLanguageFor by remember { mutableStateOf<String?>(null) }
    var removing by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val file = withContext(Dispatchers.IO) { downloadFile(loadTranslationSource().indexUrl) }
        isIndexMissing = file == null
        index = file?.let { parseTranslationIndex(it.decodeToString()) } ?: TranslationIndex(emptyList())
    }

    fun importZip() {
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

    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        // Il titolo usa un carattere da terminale, come i computer su cui si giocava Zork.
        val titleStyle = TextStyle(
            color = palette.text,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = gameFontFamily("ibm-plex-mono"),
        )
        BasicText(text.appTitle, style = titleStyle)
        Spacer(Modifier.height(16.dp))

        for (game in supportedGames) {
            val entry = entries.firstOrNull { it.game.id == game.id }
            GameCard(game, entry, text, palette) {
                if (entry?.status == GameStatus.READY) onPlay(game.id) else importZip()
            }
            if (entry != null) {
                val isReady = entry.status == GameStatus.READY
                val packs = index?.let { found -> packsFor(found, listOf(entry.game)).map { it.second } }.orEmpty()
                Spacer(Modifier.height(2.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isReady) {
                        val languageName = entry.game.language
                            ?.let { language -> packs.firstOrNull { it.language == language }?.languageName ?: language }
                            ?: text.english
                        SimpleButton("${text.language}: $languageName", palette) {
                            choosingLanguageFor = if (choosingLanguageFor == game.id) null else game.id
                            removing = null
                        }
                    }
                    SimpleButton(text.removeGame, palette) {
                        removing = if (removing == game.id) null else game.id
                        choosingLanguageFor = null
                    }
                }
                if (isReady && choosingLanguageFor == game.id) {
                    LanguageChoice(
                        entry, packs, isLoading = index == null, isIndexMissing, library, text, palette,
                    ) { result ->
                        entries = library.list()
                        choosingLanguageFor = null
                        message = result
                    }
                }
                if (removing == game.id) {
                    ConfirmRemoveGame(game, text, palette, onCancel = { removing = null }) { alsoSaves ->
                        library.remove(game.id)
                        if (alsoSaves) saves.deleteGame(game.id)
                        entries = library.list()
                        removing = null
                        message = "${text.gameRemoved}: ${game.title}"
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(8.dp))
        SimpleButton(text.importTranslation, palette) {
            pickFile { file ->
                val catalog = library.installTranslation(file)
                entries = library.list()
                message = if (catalog != null) "${text.translationDone}: ${catalog.language}" else text.translationRejected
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

// Un gioco pronto ha il bordo del colore dei comandi, così si vede che si può giocare;
// un segnaposto ha il bordo normale e dice che si tocca per importare lo zip.
@Composable
private fun GameCard(game: SupportedGame, entry: LibraryEntry?, text: UiText, palette: Palette, onClick: () -> Unit) {
    val isReady = entry?.status == GameStatus.READY
    val label = when {
        isReady -> game.title
        entry != null -> "${game.title}\n${text.needsReimport}"
        else -> "${game.title}\n${text.tapToImport}"
    }
    BasicText(
        text = label,
        style = TextStyle(color = palette.text, fontSize = 18.sp),
        modifier = Modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth()
            .border(1.dp, if (isReady) palette.command else palette.border)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    )
}

// Le lingue di un gioco: l'inglese originale e i pacchetti pubblicati per la sua versione.
// Scegliere un pacchetto lo scarica, ne controlla l'impronta e lo installa; scegliere l'inglese toglie la traduzione.
// Rete e scaricamento girano fuori dal thread dell'interfaccia (Dispatchers.IO).
// L'unica lingua delle traduzioni per ora; il pulsante della traduzione già sul telefono la cerca.
private const val SAVED_TRANSLATION_LANGUAGE = "it"

@Composable
private fun LanguageChoice(
    entry: LibraryEntry,
    packs: List<AvailablePack>,
    isLoading: Boolean,
    isIndexMissing: Boolean,
    library: GameLibrary,
    text: UiText,
    palette: Palette,
    onDone: (message: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var downloading by remember { mutableStateOf<AvailablePack?>(null) }
    val game = entry.game
    // Senza rete l'elenco dei pacchetti è vuoto: la traduzione già sul telefono si può comunque riprendere.
    val savedLanguages = remember(game.language, packs) {
        listOf(SAVED_TRANSLATION_LANGUAGE).filter { language ->
            packs.none { it.language == language } && library.readTranslation(game.id, language) != null
        }
    }

    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // L'inglese non cancella la traduzione: tornando all'italiano senza rete si usa quella già scaricata.
        SimpleButton(text.english, palette, selected = game.language == null) {
            library.chooseLanguage(game.id, null)
            onDone("${text.translationRemoved}: ${game.title}")
        }
        for (language in savedLanguages) {
            SimpleButton(text.savedTranslation, palette, selected = game.language == language) {
                library.chooseLanguage(game.id, language)
                onDone("${text.translationDone}: ${game.title}")
            }
        }
        for (pack in packs) {
            val label = if (downloading == pack) "${text.downloading} ${pack.languageName}" else pack.languageName
            SimpleButton(label, palette, selected = game.language == pack.language) {
                if (downloading != null) return@SimpleButton
                downloading = pack
                scope.launch {
                    val catalog = withContext(Dispatchers.IO) {
                        downloadFile(pack.url)?.let { library.installDownloadedPack(pack, it) }
                    }
                    downloading = null
                    // Senza rete va bene anche la traduzione già sul telefono, se c'è.
                    val isReady = catalog != null || library.chooseLanguage(game.id, pack.language)
                    onDone(if (isReady) "${text.translationDone}: ${game.title}, ${pack.languageName}" else text.downloadFailed)
                }
            }
        }
    }
    val note = when {
        isLoading -> text.loadingTranslations
        isIndexMissing -> text.indexMissing
        packs.isEmpty() -> text.noTranslations
        else -> null
    }
    if (note != null) {
        Spacer(Modifier.height(4.dp))
        BasicText(note, style = TextStyle(color = palette.text, fontSize = 13.sp))
    }
}

// Togliere un gioco lo riporta a segnaposto. Non si può annullare, quindi serve una seconda scelta:
// solo il gioco (i salvataggi restano per quando lo si reimporta) oppure anche salvataggi e mappa.
@Composable
private fun ConfirmRemoveGame(
    game: SupportedGame,
    text: UiText,
    palette: Palette,
    onCancel: () -> Unit,
    onRemove: (alsoSaves: Boolean) -> Unit,
) {
    Spacer(Modifier.height(6.dp))
    BasicText("${text.removeGameQuestion} ${game.title}?", style = TextStyle(color = palette.text))
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SimpleButton(text.removeGameOnly, palette) { onRemove(false) }
        SimpleButton(text.removeGameAndSaves, palette) { onRemove(true) }
        SimpleButton(text.no, palette, onClick = onCancel)
    }
}
