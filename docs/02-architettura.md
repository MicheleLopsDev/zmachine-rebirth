# Architettura

**Versione:** 2.2 (analisi, prima del codice)
**Deriva da:** pre analisi v2.1, aggiornata con le decisioni in [Decisioni](01-decisioni.md).

---

## 1. Obiettivo

Un interprete Z-Machine open source in Kotlin che esegue i file di gioco originali (`.z3`) con un'interfaccia moderna in stile librogame, comandi senza tastiera, traduzione multilingua, automap e audio facoltativo.

Il primo obiettivo è la trilogia di Zork (Z-Machine versione 3). Il motore resta comunque compatibile con altri giochi Z-Machine v3; le versioni 5 e 8 e i contenitori `.zblorb` sono rimandati a dopo la prima versione.

## 2. Vincoli

- **Motore in Kotlin puro**: `:engine-zmachine` non dipende da Android né da Compose. Si testa con normali unit test e gira su ogni piattaforma.
- **Nessun file di gioco nel progetto**: l'utente carica il proprio file (Storage Access Framework su Android, finestra di selezione su PC).
- **Asset solo da fonti libere**: prima da archivi open source (CC0, pubblico dominio o licenza compatibile), altrimenti generati con l'IA; sempre con crediti nel `manifest.json`.
- **Distribuzione gratuita**: Play Store per Android, itch.io per PC (vedi [Distribuzione](07-distribuzione.md)). Il targetSdk segue i requisiti del Play Store, il minSdk resta il più basso possibile.
- **Illustrazioni dimensionate dopo l'estrazione**: quante e dove si decide solo dopo aver estratto testi e mappa con il [tool di estrazione](04-tool-di-estrazione.md), in una fase di analisi dedicata (fase 7) prima di qualsiasi codice del gioco.
- **Stato deterministico e reversibile**: ogni turno produce uno snapshot compatto per l'undo.
- **Android Studio come ambiente di riferimento** (sezione 9).
- **Semplicità prima della novità**: codice leggibile, poche dipendenze, versioni stabili e collaudate. Quando un meccanismo standard basta, si usa quello anche se è più vecchio.
- **Budget zero e un solo sviluppatore**: è un progetto open source portato avanti da una persona. Nessuna spesa oltre all'abbonamento già attivo: niente artisti, servizi o librerie a pagamento. Ogni risorsa deve essere gratuita, libera o prodotta in proprio.
- **Codice da esempio**: chi inizia con Kotlin deve poterlo seguire. Poche astrazioni, pochi commenti, solo sul perché o su ciò che merita attenzione (vedi [Stile del codice](06-stile-del-codice.md)).
- **Massima compatibilità Android**: `minSdk` il più basso consentito da Compose, da fissare al primo setup.

## 3. Moduli

| Modulo | Tipo | Responsabilità |
| --- | --- | --- |
| `:engine-zmachine` | Libreria KMP (target JVM e Android) | Header, memoria, Z-string, abbreviazioni, albero oggetti, dizionario, esecuzione istruzioni v3, snapshot e undo, salvataggi Quetzal |
| `:content-pack` | Libreria KMP (target JVM e Android) | Riconoscimento del gioco (release, serial, checksum), lettura dei pacchetti, traduzione multilingua, mappa dei comandi, icone, illustrazioni, audio |
| `:shared-ui` | Libreria KMP con Compose Multiplatform | Tutta l'interfaccia: lettura librogame, pad a frecce, barra verbi, inventario, automap, note, salvataggi, impostazioni |
| `:app` | Applicazione Android | Solo il punto di ingresso Android (Activity) che mostra `:shared-ui` |
| `:tools-extractor` | Applicazione JVM da riga di comando | Analisi del file di gioco ed esportazione del catalogo |

È la struttura raccomandata per Kotlin Multiplatform con Android Gradle Plugin 9: la UI condivisa in una libreria e ogni piattaforma con il suo piccolo modulo di ingresso. Quando arriverà la versione PC si aggiungerà un modulo `:desktop-app` accanto ad `:app`.

Pacchetto base del codice: `io.github.michelelopsdev.zmachinerebirth`.

Le parti specifiche per piattaforma sono poche e si risolvono con `expect`/`actual`. Android e PC girano entrambi sulla JVM, quindi le impostazioni usano lo stesso meccanismo: un file `Properties` nella cartella privata dell'app. La verifica dei file di gioco (SHA-256, estrazione dallo zip, controllo dell'header) è invece tutta in codice comune, in `:content-pack`: la piattaforma consegna solo i byte del file scelto (vedi [Analisi dell'archivio di Zork I](10-analisi-archivio-zork1.md#4-cosa-servirà-per-leggere-larchivio)).

| Funzione | Android | PC |
| --- | --- | --- |
| Scelta del file di gioco (zip o storia) | Storage Access Framework: memoria interna e scheda SD, senza permessi | Finestra di selezione file |
| SHA-256 e lettura zip | `MessageDigest` e `ZipInputStream` | Uguale ad Android |
| Audio | API audio Android | Audio JVM |
| Impostazioni | File `Properties` standard di Java | File `Properties` standard di Java |

L'audio, all'inizio, resta dentro `:shared-ui`. Diventa un modulo a sé solo se cresce.

## 4. Anatomia della Z-Machine v3

1. **Header (primi 64 byte)**: versione, release, serial, checksum e puntatori alle aree di memoria.
2. **Memoria dinamica e variabili globali**: lo stato della partita. In v3 la **globale 0** contiene l'oggetto della stanza corrente, ed è quella che la riga di stato mostra.
3. **Albero degli oggetti**: stanze, contenitori, inventario. Ogni oggetto ha 32 attributi, un nome breve e delle proprietà, tra cui le uscite delle stanze, i sinonimi e gli aggettivi.
4. **Dizionario**: le parole riconosciute dal parser, troncate a 6 caratteri in v3.
5. **Z-string e istruzioni**: il motore avanza il *program counter*, decodifica istruzioni e operandi, stampa testo e si ferma quando il gioco chiede input.

### Ciclo di un turno

1. Il giocatore invia un comando con il pad a frecce, la barra dei verbi o il testo libero.
2. `:content-pack` traduce il comando nelle parole del dizionario del gioco.
3. La VM esegue fino alla successiva richiesta di input.
4. L'output passa dal livello di traduzione (vedi [Traduzione multilingua](03-traduzione-multilingua.md)).
5. La UI riceve i nuovi blocchi narrativi, la stanza corrente, l'inventario, il punteggio e le mosse.

## 5. Controlli senza tastiera

I controlli di questa sezione fanno parte della modalità **migliorata**; la modalità classica usa solo l'input testuale (vedi [Modalità di gioco](08-modalita-di-gioco.md)).

### Pad a frecce

Le direzioni sono dieci, perché Zork usa molto le diagonali:

- Nord, Sud, Est, Ovest
- Nord-Est, Nord-Ovest, Sud-Est, Sud-Ovest
- Su, Giù

Si aggiungono **Entra** ed **Esci**. Ogni freccia invia la direzione al parser e aggiorna l'automap in base al risultato: stanza cambiata, oppure uscita bloccata.

### Barra dei verbi

I verbi della barra devono esistere nella grammatica del gioco. Il tool di estrazione produce l'elenco reale; quello iniziale per Zork è:

| Verbo | Comando inviato | Bersagli |
| --- | --- | --- |
| Esamina | `examine` | 1 |
| Prendi | `take` | 1 |
| Lascia | `drop` | 1 |
| Apri | `open` | 1 |
| Chiudi | `close` | 1 |
| Accendi | `turn on` | 1 |
| Spegni | `turn off` | 1 |
| Attacca | `attack ... with ...` | 2 |
| Metti | `put ... in ...` | 2 |
| Dai | `give ... to ...` | 2 |

"Usa" e "Parla" non ci sono: il parser di Zork non li conosce. Per i verbi a due bersagli la barra mostra in modo esplicito il passo in corso.

Toccando un oggetto, la parola inviata al parser è quella del dizionario collegata all'oggetto (per esempio `lamp`), non il nome stampato.

### Input testuale

Resta disponibile per chi vuole scrivere. Il testo passa dalla mappa dei comandi della lingua scelta (vedi [Traduzione multilingua](03-traduzione-multilingua.md)).

## 6. Lettura stile librogame

Il gioco resta un parser: lo stile librogame riguarda l'impaginazione, non scelte guidate.

- Blocchi narrativi separati: descrizione della stanza, esito dell'azione, messaggi di sistema.
- Storico consultabile dei paragrafi recenti.
- Riquadro superiore per l'illustrazione, facoltativo, comprimibile ed espandibile, con dissolvenza.

## 7. Automap, undo e salvataggi

- **Automap**: gran parte della mappa si ricava in modo statico dalle proprietà di uscita delle stanze (vedi [Tool di estrazione](04-tool-di-estrazione.md)). Sullo schermo compaiono solo le stanze già visitate, con la posizione attuale, le uscite note e una nota personale per stanza. Il disegno usa un `Canvas` Compose.
- **Undo**: a ogni turno si conserva uno snapshot della memoria dinamica e dello stack. In Zork la memoria dinamica è piccola, quindi si possono tenere molte mosse.
- **Salvataggi**: formato **Quetzal** standard, compatibile con altri interpreti, più un file di metadati (data, stanza, punteggio, mosse, nota). Salvataggi separati dai file di gioco.

## 8. Illustrazioni, icone e audio

- **Illustrazioni** per stanza o zona, in WebP o vettoriali, da fonti libere.
- **Icone** per verbi, direzioni e oggetti da set open source, con icona generica di riserva.
- **Effetti sonori** su eventi: passo, uscita bloccata, raccolta, punteggio, comando non valido.
- **Musica ambientale** per zona, con dissolvenza al cambio di zona.
- **Controlli separati** per musica, effetti e volume.

### Schema del `manifest.json`

```json
{
  "format_version": 3,
  "game": {
    "title": "Zork I: The Great Underground Empire",
    "z_version": 3,
    "release": 0,
    "serial": "000000",
    "checksum": "0000"
  },
  "languages": ["it", "en"],
  "credits": [
    { "asset": "rooms/forest.webp", "author": "...", "license": "CC0", "source": "https://..." }
  ],
  "visuals": {
    "room_images": { "<numero oggetto stanza>": "rooms/<nome>.webp" },
    "default_room_image": "rooms/generic.webp",
    "verb_icons": { "examine": "icons/verbs/examine.svg" },
    "object_icons": { "<numero oggetto>": "icons/objects/<nome>.svg" },
    "fallback_object_icon": "icons/objects/generic.svg"
  },
  "audio": {
    "bgm_zones": {
      "surface": { "track": "audio/bgm_wind.ogg", "rooms": [] }
    },
    "sfx_events": {
      "move": "audio/sfx_step.ogg",
      "blocked": "audio/sfx_blocked.ogg",
      "take": "audio/sfx_pickup.ogg",
      "score": "audio/sfx_chime.ogg"
    }
  }
}
```

Release, serial e checksum si compilano con i valori della release supportata, letti dal tool di estrazione sul file reale. Le chiavi di stanze e oggetti sono i numeri di oggetto della Z-Machine.

## 9. Compatibilità con Android Studio

- **Gradle Kotlin DSL** in tutti i moduli e un unico **version catalog** in `gradle/libs.versions.toml`.
- **Kotlin Multiplatform** con il plugin Android per le librerie KMP.
- Codice condiviso in `commonMain`, test in `commonTest`, eseguibili dal pannello dei test di Android Studio.
- **`:tools-extractor`** come target JVM con un `main`, lanciato da una configurazione di esecuzione con il percorso del file `.z3` come argomento.
- **`:app`** installabile sul telefono con il pulsante Run.

### Versioni fissate alla fase 0

| Componente | Versione | Perché |
| --- | --- | --- |
| Gradle | 9.4.1 | Minimo richiesto da AGP 9.2 |
| Android Gradle Plugin | 9.2.1 | Stabile da aprile 2026, non l'ultima (9.3) |
| Kotlin | 2.4.21 | Ultima patch della 2.4, non la 2.5 appena uscita |
| Compose Multiplatform | 1.11.1 | La 1.12 richiede compileSdk 37; la 1.11 funziona con compileSdk 36 |
| AndroidX Activity | 1.13.0 | Stabile |
| JDK | 17 o superiore | Richiesto da AGP 9 |
| compileSdk / targetSdk | 36 | Requisito del Play Store dal 31 agosto 2026 |
| minSdk | 23 (Android 6.0) | Il più basso supportato dalle librerie AndroidX attuali |

Serve una versione di Android Studio recente, che supporti AGP 9.2.
- Versioni (Kotlin, Android Gradle Plugin, Compose Multiplatform) fissate al primo setup: stabili e collaudate, compatibili con l'Android Studio installato, senza inseguire l'ultima uscita.
- Dipendenze ridotte al minimo: ogni libreria aggiunta va motivata in [Decisioni](01-decisioni.md).

## 10. Piano a fasi

| Fase | Contenuto | Finita quando |
| --- | --- | --- |
| 0 | Struttura KMP, version catalog, moduli vuoti | Il progetto si apre in Android Studio ed esegue un test vuoto |
| 1 | Header e memoria | Versione, release e serial coincidono con infodump |
| 2 | Abbreviazioni e Z-string | Le stringhe coincidono con txd |
| 3 | Albero oggetti e dizionario | Oggetti e parole coincidono con infodump |
| 4 | Disassemblatore e stringhe in linea | Routine e stringhe coincidono con txd |
| 5 | Mappa delle uscite e grammatica | La mappa di Zork I corrisponde al sorgente MIT |
| 6 | Esportazione e strumento desktop | I file del catalogo si generano da Android Studio |
| 7 | **Analisi delle risorse** (nessun codice): cosa serve davvero (illustrazioni, icone, audio, testi) e come ottenerlo gratis, prima da archivi open source e poi con l'IA, secondo le regole di [Licenze e marchi](05-licenze-e-marchi.md#5-licenze-degli-asset) | Documento di analisi approvato dal maintainer |
| 8 | Esecuzione istruzioni v3, turno, undo, Quetzal | Zork I si gioca da riga di comando su PC |
| 9 | UI librogame, pad, barra verbi, inventario, automap | Zork I si gioca sul telefono |
| 10 | Traduzione multilingua | Zork I in italiano con fallback inglese |
| 11 | Illustrazioni e audio | Pacchetto di prova con crediti completi |
| 12 | Pubblicazione | APK sul Play Store e build PC su itch.io, gratuite |

Chi scrive cosa si decide all'inizio di ogni sessione di sviluppo. L'assistente presenta la lista delle classi e delle risorse da implementare, e il maintainer sceglie quelle che vuole scrivere: per quelle l'assistente prepara una traccia (cosa fa, ingressi e uscite, casi limite, casi di test), poi verifica e revisiona. Il resto lo implementa l'assistente.

## 11. Test di conformità

- Unit test per ogni lettore del motore.
- Confronto automatico con l'output di txd e infodump sugli stessi file.
- Suite di conformità della comunità (Czech, Praxix), nelle parti applicabili alla v3.
- Partite di riferimento registrate (sequenze di comandi e output atteso), confrontate con un interprete esistente come Frotz.
