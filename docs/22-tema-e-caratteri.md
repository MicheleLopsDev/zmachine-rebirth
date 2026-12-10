# Tema e caratteri

*Analisi scritta e implementata il 10 dicembre 2026 su richiesta del maintainer: "voglio poter scegliere il tema chiaro e quello scuro e su Android anche seguire il sistema, voglio poter scegliere i font, dimensione, grassetto ecc. e colore; font open source".*

**Obiettivo**: dal telefono si sceglie l'aspetto del testo del gioco (tema, carattere, dimensione, grassetto, interlinea, colore). Le scelte restano anche dopo aver chiuso l'app. Il gioco e l'interprete non cambiano: cambia solo `:shared-ui`, più due righe in `MainActivity`.

## 1. Cosa si potrà scegliere

| Impostazione | Valori | Predefinito | Note |
| --- | --- | --- | --- |
| Tema | Segui il sistema, Chiaro, Scuro | Segui il sistema | Vale per tutta l'app (sfondo, testi, bordi dei pulsanti) |
| Carattere | Elenco della sezione 3 | JetBrains Mono | Solo per il testo del gioco, la riga di stato e il campo del comando |
| Dimensione | da 12 a 28, a passi di 1 | 15 (quella di oggi) | In `sp`: rispetta anche la dimensione del testo scelta nelle impostazioni di Android |
| Grassetto | Sì, No | No | Usa il file Bold vero del carattere, non un grassetto finto |
| Interlinea | Normale, Ampia, Molto ampia (1,2 / 1,4 / 1,6) | Normale | Il testo di Zork è fitto: un po' d'aria aiuta su schermi lunghi |
| Colore del testo | Tavolozza della sezione 4, diversa per tema chiaro e scuro | Il primo colore del tema | Si ricorda un colore per il tema chiaro e uno per lo scuro: con "Segui il sistema" di giorno e di notte si ritrova il proprio colore |

La schermata **Impostazioni** si apre con un pulsante nella libreria e uno nella riga in alto della partita. In fondo c'è un'**anteprima**: qualche riga di Zork I scritta con le scelte del momento, così si vede subito l'effetto.

### Seguire il sistema

- Compose ha già `isSystemInDarkTheme()` in `foundation`: funziona nel codice comune, senza codice Android in più. Quando l'utente cambia tema dal sistema, l'app si aggiorna da sola.
- Il tema scuro di sistema esiste da Android 10 (API 29). Sui telefoni da Android 6 a 9 (minSdk 23) "Segui il sistema" vale come tema chiaro. Si possono comunque scegliere Chiaro o Scuro a mano.
- La versione PC, quando ci sarà, usa la stessa funzione: dove il sistema operativo non lo dice, vale il tema chiaro.

### Barre di sistema su Android

Con targetSdk 36 l'app disegna anche sotto la barra di stato e quella di navigazione. Le icone di quelle barre (ora, batteria) devono essere scure sul tema chiaro e chiare sul tema scuro, altrimenti non si vedono. `App` avvisa la piattaforma quando il tema cambia, e `MainActivity` chiama `enableEdgeToEdge` con lo stile giusto (funzione standard di `androidx.activity`, già presente).

## 2. Dove si salvano le scelte

Nel file `settings.properties` che l'app usa già per ricordare l'ultima partita (`readSettings` e `writeSettings`, con `java.util.Properties`). Nessuna libreria nuova.

```properties
theme=system
font=jetbrains-mono
fontSize=15
bold=false
lineHeight=1.2
textColorLight=ink
textColorDark=amber
```

Un valore mancante o sbagliato (per esempio scritto a mano) fa usare il predefinito: l'app non si deve mai bloccare per un file di impostazioni rovinato.

## 3. I caratteri

Tutti con licenza **SIL Open Font License 1.1** (OFL), verificata sul file `OFL.txt` del repository ufficiale di ogni carattere e sulla copia in Google Fonts. L'OFL permette di includere i caratteri in un'app, anche distribuita negli store, a patto di:

- distribuire insieme il testo della licenza (si mette il file `OFL.txt` di ognuno accanto al carattere e nella schermata Informazioni);
- non venderli da soli;
- se si modificano, non usare il "nome riservato" (Reserved Font Name). Noi non li modifichiamo, quindi i nomi restano.

### Proposta

| N. | Carattere | Tipo | Perché | Licenza e nome riservato | File | Peso |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | JetBrains Mono | Monospaziato | Aspetto da terminale come l'originale, molto leggibile anche piccolo; predefinito | OFL 1.1, nessun nome riservato | Regular, Bold | 530 KB |
| 2 | IBM Plex Mono | Monospaziato | Alternativa monospaziata più "da macchina da scrivere" | OFL 1.1, nome riservato "Plex" | Regular, Bold | 340 KB |
| 3 | Literata | Con grazie | Nato per leggere libri sullo schermo (Google Play Libri): Zork si legge come un racconto | OFL 1.1, nessun nome riservato | Regular, Bold | 640 KB |
| 4 | Atkinson Hyperlegible Next | Senza grazie | Del Braille Institute, pensato per chi vede poco: lettere ben distinte (I, l, 1) | OFL 1.1, nessun nome riservato | Regular, Bold | 130 KB |
| 5 | OpenDyslexic | Senza grazie | Per chi ha la dislessia | OFL 1.1, nome riservato "OpenDyslexic" | Regular, Bold | 360 KB |
| 6 | VT323 (facoltativo) | Monospaziato | Imita i terminali degli anni '80; adatto alla futura modalità classica | OFL 1.1, nessun nome riservato | Solo Regular: il grassetto sarebbe finto | 150 KB |

Con i primi cinque l'APK cresce di circa 2 MB (oggi è piccolo, quindi si nota ma non pesa sull'uso). Si usano i file **statici** Regular e Bold, non quelli "variabili" con tutti i pesi in un file: i caratteri variabili su Android funzionano bene solo da Android 8 (API 26), mentre noi partiamo da Android 6.

Fonti dei file: repository ufficiali [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono), [IBM Plex](https://github.com/IBM/plex), [Literata](https://github.com/googlefonts/literata), [Atkinson Hyperlegible Next](https://github.com/googlefonts/atkinson-hyperlegible-next), [OpenDyslexic](https://github.com/antijingoist/opendyslexic), VT323 da [Google Fonts](https://github.com/google/fonts/tree/main/ofl/vt323). Licenze controllate su [google/fonts, cartella ofl](https://github.com/google/fonts/tree/main/ofl) e sui file `OFL.txt` dei repository.

### Come si includono: due modi

| Modo | Come | Pro | Contro |
| --- | --- | --- | --- |
| **A. Risorse di Compose Multiplatform** (consigliato) | I file in `shared-ui/src/commonMain/composeResources/font/`; si usano con `Font(Res.font.jetbrainsmono_regular)` | Modo standard di JetBrains; stesso codice su Android e PC; niente `expect`/`actual` | Una dipendenza in più (`components-resources`, Apache 2.0) e una classe `Res` generata da Gradle |
| B. Risorse Android | I file in `app/src/main/res/font/`, passati da `MainActivity` all'interfaccia | Nessuna dipendenza nuova | Solo Android: per il PC servirebbe un secondo modo di caricarli; l'interfaccia comune riceve i caratteri dall'esterno |

### Elenco in JSON

Per la regola sulle [risorse in JSON](13-formato-delle-risorse.md), nomi e crediti stanno in `fonts.json`:

```json
[
  {
    "id": "jetbrains-mono",
    "name": "JetBrains Mono",
    "author": "JetBrains",
    "license": "SIL Open Font License 1.1",
    "source": "https://github.com/JetBrains/JetBrainsMono",
    "hasBold": true
  }
]
```

Il collegamento tra `id` e i file (`Res.font....`) resta nel codice, in un `when` di poche righe, perché la classe `Res` è generata e non si può scrivere in JSON. Un test controlla che ogni `id` di `fonts.json` abbia il suo carattere nel codice.

## 4. Temi e colori

I colori stanno in `themes.json`, uno per tema. La tavolozza del testo è corta e scelta perché si legga bene sullo sfondo del suo tema (contrasto almeno 4,5:1, il minimo delle linee guida WCAG AA per il testo).

```json
{
  "light": {
    "background": "#FAF8F2",
    "border": "#8A8A8A",
    "statusBar": "#ECE8DD",
    "textColors": [
      { "id": "ink", "name": "Inchiostro", "color": "#1E1E1E" },
      { "id": "sepia", "name": "Seppia", "color": "#5B4636" },
      { "id": "blue", "name": "Blu notte", "color": "#1F3A5F" }
    ]
  },
  "dark": {
    "background": "#121212",
    "border": "#6E6E6E",
    "statusBar": "#1E1E1E",
    "textColors": [
      { "id": "chalk", "name": "Gesso", "color": "#E6E6E6" },
      { "id": "amber", "name": "Ambra", "color": "#FFB000" },
      { "id": "green", "name": "Fosforo verde", "color": "#33FF66" }
    ]
  }
}
```

Ambra e fosforo verde ricordano i monitor d'epoca su cui si giocava Zork. I valori sono una prima proposta: si sistemano provandoli sul telefono.

### Colore libero o tavolozza

| Modo | Pro | Contro |
| --- | --- | --- |
| **Tavolozza fissa per tema** (consigliato) | Semplice, sempre leggibile, si sceglie con un tocco | Meno libertà |
| Selettore libero (cerchio dei colori o codice esadecimale) | Massima libertà | Più codice; si può scegliere un colore illeggibile; in Compose foundation non c'è un selettore pronto, andrebbe scritto o preso da una libreria |

## 5. Effetti sul codice

- `:engine-zmachine` e `:content-pack`: nessun cambiamento.
- `:shared-ui`: un piccolo modello delle impostazioni, il caricamento di temi e caratteri, la nuova schermata, e le schermate esistenti che leggono colori e stile dal tema invece di `Color.White`, `Color.Gray` e `FontFamily.Monospace` scritti nel codice.
- `:app`: `enableEdgeToEdge` con lo stile delle barre secondo il tema.
- I colori e lo stile si passano come parametri alle schermate (`palette`, `gameTextStyle`), senza `CompositionLocal`: si vede da dove arrivano, ed è più facile da seguire per chi inizia con Compose.
- Niente Material: si continua con foundation e `SimpleButton` (che riceve i colori del tema). Le scelte nella schermata Impostazioni sono pulsanti affiancati, e la dimensione si cambia con due pulsanti "A−" e "A+", senza slider (lo slider è in Material).

## 6. Lista di classi e risorse

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:shared-ui` | `composeResources/font/*.ttf` e `OFL-*.txt` | I file dei caratteri scelti e le loro licenze | Facile |
| 2 | `:shared-ui` | `resources/fonts.json` | Elenco dei caratteri con nome, autore, licenza, fonte | Facile |
| 3 | `:shared-ui` | `resources/themes.json` | Colori dei temi chiaro e scuro e tavolozza del testo | Facile |
| 4 | `:shared-ui` | `ReadingSettings.kt` | Le scelte dell'utente (data class) e la lettura/scrittura da e verso la mappa di `settings.properties`, con i valori predefiniti per quelli mancanti o sbagliati | Facile |
| 5 | `:shared-ui` | `Palette.kt` | Carica `themes.json` (kotlinx.serialization) e sceglie i colori secondo il tema scelto e `isSystemInDarkTheme()` | Facile |
| 6 | `:shared-ui` | `GameFonts.kt` | Da `id` del carattere e grassetto a `FontFamily`; costruisce lo `TextStyle` del gioco (carattere, dimensione, peso, interlinea, colore) | Facile |
| 7 | `:shared-ui` | `SettingsScreen.kt` | La schermata con le scelte e l'anteprima | Media |
| 8 | `:shared-ui` | `App.kt`, `GameScreen.kt`, `LibraryScreen.kt`, `SimpleButton.kt` | Usano tema e stile; pulsante Impostazioni nella libreria e nella partita | Facile |
| 9 | `:shared-ui` | `UiText.kt` e `ui-it.json` | Testi della nuova schermata | Facile |
| 10 | `:app` | `MainActivity.kt` | Barre di sistema secondo il tema | Facile |
| 11 | Gradle | `libs.versions.toml`, `shared-ui/build.gradle.kts` | Dipendenza `components-resources` (solo con il modo A) | Facile |
| 12 | Test | `ReadingSettingsTest.kt`, `PaletteTest.kt`, `GameFontsTest.kt` | Valori predefiniti, valori sbagliati, andata e ritorno nel file; `themes.json` e `fonts.json` si leggono; ogni carattere di `fonts.json` esiste nel codice | Facile |

I numeri 4, 5 e 6 sono codice Kotlin puro o quasi, con test: sono i più adatti da scrivere per chi vuole esercitarsi.

## 7. Decisioni

Prese dal maintainer il 10 dicembre 2026: modo A (risorse di Compose Multiplatform), i primi cinque caratteri, tavolozza fissa con colori "visibili rispetto allo sfondo", nessuna classe scritta dal maintainer per ora. Le altre due righe seguono la raccomandazione.

| Domanda | Opzioni | Scelta |
| --- | --- | --- |
| Come includere i caratteri | A. risorse Compose Multiplatform; B. risorse Android | A |
| Quali caratteri | I sei della sezione 3, o una parte | I primi cinque; VT323 forse con la modalità classica |
| Colore del testo | Tavolozza fissa; selettore libero | Tavolozza fissa |
| A cosa si applicano carattere e dimensione | Solo al testo del gioco; a tutta l'app | Solo al testo del gioco: i pulsanti restano uguali e non escono dallo schermo con caratteri grandi |
| Interlinea | Sì, tra le impostazioni; no | Sì, tre valori |

## 8. Implementazione

Tutto il codice è dell'assistente.

- `PaletteTest` calcola il rapporto di contrasto WCAG di ogni colore del testo (e del colore dei comandi) sullo sfondo del suo tema e fallisce sotto 4,5:1. Così "visibile rispetto allo sfondo" è controllato a ogni build, anche se un giorno si cambia `themes.json`. Per questo la tavolozza ha quattro colori per tema invece di tre (aggiunti "Verde bosco" e "Sabbia").
- `androidResources { enable = true }` nel blocco `android` di `:shared-ui` serve perché i file di `composeResources` finiscano nell'APK con il plugin `com.android.kotlin.multiplatform.library`.
- La classe generata sta in `io.github.michelelopsdev.zmachinerebirth.ui.resources.Res`.
- Aprendo le impostazioni durante una partita, la schermata di gioco si chiude e si riapre dal salvataggio automatico: è lo stesso meccanismo di quando si riapre l'app, quindi non si perde nulla.
- `MainActivity` aggiunge `uiMode` a `configChanges`: cambiando il tema del sistema l'app si aggiorna senza ricrearsi.
- Test nuovi: `ReadingSettingsTest`, `PaletteTest`, `GameFontsTest` (più `TranscriptTextTest` e `CommandHistoryTest` per le [migliorie](23-migliorie-per-il-giocatore.md)): 19 test, 100 in tutto il progetto.
- Con i caratteri l'APK di debug pesa 10,6 MB. Poi si sono aggiunti i file corsivi per gli [oggetti evidenziati](25-oggetti-evidenziati.md).
- Provata sull'emulatore Android con Zork I in italiano: i cinque caratteri, tema scuro, "Segui il sistema" che passa da chiaro a scuro quando cambia il sistema, impostazioni che restano dopo aver chiuso l'app, partita ripresa tornando dalle impostazioni, comandi evidenziati e "↑".

### Come provarla

1. Installare l'APK (`app/build/outputs/apk/debug/app-debug.apk`) o avviare `app` da Android Studio.
2. Dalla libreria o dalla partita toccare **Impostazioni**.
3. Cambiare tema, carattere, dimensione, grassetto, interlinea e colore: l'anteprima in fondo cambia subito. Tornare con **Indietro**.
4. Con "Segui il sistema", attivare o disattivare il tema scuro di Android: l'app cambia da sola.
5. Chiudere e riaprire l'app: le scelte restano.

## Fonti

- [Multiplatform resources, documentazione JetBrains](https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-images-resources.html): cartella `composeResources/font` e accesso con `Res.font`.
- [google/fonts, cartella ofl](https://github.com/google/fonts/tree/main/ofl): file `OFL.txt` di JetBrains Mono, IBM Plex Mono, Literata, Atkinson Hyperlegible Next, VT323.
- [OpenDyslexic, OFL.txt](https://github.com/antijingoist/opendyslexic/blob/master/OFL.txt).
- [SIL Open Font License 1.1](https://openfontlicense.org/).
