# Versione per PC

**Stato:** fatto (10 dicembre 2026). Il maintainer ha chiesto di fare tutto all'assistente, senza classi da scrivere, e ha scelto lo zip portabile.

La versione per PC usa lo stesso codice comune dell'app Android: interprete, libreria, traduzioni e interfaccia sono già in `engine-zmachine`, `content-pack` e `shared-ui`, che hanno già il target `jvm`. Manca solo il punto di ingresso per il PC, come `app` lo è per Android.

## 1. Cosa serve

| Cosa | Su Android | Sul PC |
| --- | --- | --- |
| Punto di ingresso | `MainActivity` in `app` | `main()` con una finestra, nel nuovo modulo `desktop` |
| Cartella privata | `filesDir` | Cartella dei dati dell'utente (vedi sotto) |
| Scelta dello zip | Selettore di sistema (Storage Access Framework) | `java.awt.FileDialog`, la finestra "Apri" di Windows |
| Campanellini | `SoundPool` | `javax.sound.sampled.Clip`, già nel JDK |
| Versione dell'app | `versionName` del pacchetto | Costante scritta da Gradle al momento della build |
| Icona | `mipmap-*` | PNG della finestra e `.ico` del programma, ricavati da `app/icon-source/zmachine.jpeg` |
| Download delle traduzioni | `HttpURLConnection` | Lo stesso codice (`Download.jvm.kt` c'è già) |

La cartella dei dati sta fuori dalla cartella del programma, così aggiornando la versione da itch.io partite e traduzioni restano:

- Windows: `%APPDATA%\ZMachineRebirth`
- macOS: `~/Library/Application Support/ZMachineRebirth`
- Linux: `~/.local/share/zmachine-rebirth`

## 2. Il modulo `desktop`

- Plugin Kotlin JVM e Compose Multiplatform (stessa versione 1.11.1), dipendenza `compose.desktop.currentOs`.
- Classi: `Main.kt` (finestra e `App()`), `DesktopFolders.kt` (cartella dei dati), `DesktopSounds.kt` (campanellini), `FilePicker.kt` (scelta del file).
- Icona: `desktop/icons/icon.ico` per il programma e `src/main/resources/icon.png` per la finestra, ritagliate dall'originale come per Android.
- I due WAV si prendono da `app/src/main/res/raw`, senza copiarli.
- Nessun codice nuovo in `shared-ui`, salvo piccoli aggiustamenti per mouse e tastiera (punto 3).

## 3. Differenze per mouse e tastiera

- **Invio** manda il comando (sul telefono lo fa il tasto "Invia" della tastiera). Da verificare che Compose Desktop chiami `onSend`.
- **Freccia su e giù** nel campo del comando ripescano i comandi precedenti, come nei terminali. Va nel codice comune: serve anche con una tastiera collegata al telefono.
- I testi dicono "tocca": sul PC si clicca. "tocca" diventa "scegli" o "clicca" dove serve, oppure si lascia: è comprensibile. Proposta: testi neutri ("Non installato: scegli lo zip del gioco").
- "Italiano (sul telefono)" diventa "Italiano (già scaricato)", valido per entrambi.
- Finestra ridimensionabile, 1000×760 all'avvio, titolo "Z-Machine Rebirth".

## 4. Pacchetto per itch.io

Compose Desktop usa `jpackage` del JDK e mette il runtime Java dentro il pacchetto: l'utente non installa nulla. Due modi:

| Modo | Come si usa | Pro | Contro |
| --- | --- | --- | --- |
| **Zip portabile** (`createDistributable` + zip) | Si scompatta e si lancia `Z-Machine Rebirth.exe` | Nessuna installazione, è il formato più comune su itch.io e l'app di itch.io lo gestisce da sola | Niente voce nel menu Start |
| **Installatore MSI** (`packageMsi`) | Doppio clic, installa in Programmi | Voce nel menu Start, disinstallazione da Windows | Serve WiX (Compose lo scarica), avviso di Windows SmartScreen più evidente senza firma |

In entrambi i casi il programma non è firmato: Windows può mostrare "Windows ha protetto il PC" la prima volta. La firma costa ogni anno e per un progetto gratuito si salta, scrivendolo nella pagina di itch.io.

`jpackage` crea solo il pacchetto del sistema su cui gira: la build per Windows si fa sul PC del maintainer. macOS e Linux si possono aggiungere dopo con GitHub Actions, che ha macchine per tutti e tre.

## 5. Distribuzione

- Pagina itch.io gratuita, con lo zip per Windows e il link al sorgente su GitHub (GPLv3).
- Stesse regole dell'app Android: il nome non contiene "Zork", i file di gioco non sono inclusi, le traduzioni si scaricano a parte.
- Lo stesso zip va anche nella release GitHub accanto all'APK.

## 6. Implementazione

- **Scelta del maintainer:** zip portabile. `./gradlew :desktop:packageZip` crea `desktop/build/dist/z-machine-rebirth-<versione>-windows.zip` (circa 57 MB, 122 MB scompattato) con `Z-Machine Rebirth.exe`, il programma e Java.
- Il Java di Android Studio non ha `jpackage`: il pacchetto si fa con **Temurin 21**, scelto con una toolchain di Gradle. Il resto della build resta com'era.
- Il runtime incluso ha solo i moduli `java.desktop`, `java.instrument` e `jdk.unsupported` (suggeriti da `./gradlew :desktop:suggestRuntimeModules`).
- Per provarlo senza pacchetto: `./gradlew :desktop:run`.
- **Invio** e **freccia su e giù** stanno in `GameScreen` (codice comune, quindi valgono anche con una tastiera collegata al telefono); `CommandHistory.next()` torna avanti fino al campo vuoto.
- Testi: "tocca" tolto dalla libreria, "Italiano (sul telefono)" diventa "Italiano (già scaricato)".
- Test: `DesktopKeysTest` apre Zork I nella finestra di prova di Compose, scrive "open mailbox", preme Invio, aspetta il volantino e ripesca il comando con la freccia su. Come gli altri test sul file reale, usa lo zip indicato in `local.properties`.

### Come provarla

1. `./gradlew :desktop:packageZip`
2. Scompattare lo zip in una cartella qualunque e lanciare `Z-Machine Rebirth.exe`.
3. Importare lo zip di Zork dalla libreria, scegliere Italiano, giocare con Invio e le frecce.
4. I dati stanno in `%APPDATA%\ZMachineRebirth`: per ripartire da zero basta cancellarla.

### Da fare dopo

- Zip nella release GitHub 0.1.4-test, fatto su richiesta del maintainer.
- Pagina itch.io (gratuita): testi e immagini in [Pagina su itch.io](37-pagina-itch.md).
- macOS e Linux con GitHub Actions, se servono.
