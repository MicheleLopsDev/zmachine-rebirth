# Zork II e Zork III

*Analisi del 10 dicembre 2026, su richiesta del maintainer: "riconvertire anche gli altri due capitoli con lo stesso modus operandi, estraiamo csv ecc."*

L'obiettivo è portare Zork II e Zork III allo stesso punto di Zork I: importazione verificata, gioco nell'app, testi in italiano con articoli accordati e comandi in italiano. Il metodo è lo stesso di Zork I.

## 1. Gli archivi

Il maintainer ha scaricato da Internet Archive gli zip DOS della stessa serie di quello di Zork I. Impronte e header sono in [Giochi supportati](09-giochi-supportati.md).

| | Zork I | Zork II | Zork III |
| --- | --- | --- | --- |
| Release / serial | 88 / 840726 | 48 / 840904 | 17 / 840727 |
| File della storia nello zip | `zork1/data/zork1.dat` | `zork2/data/zork2.dat` | `zork3/DATA/ZORK3.DAT` |
| Checksum dell'header | `a129` | `d899` | `2e7a` |
| Testi estratti | 1.743 | 1.758 | 1.469 |

Differenze rispetto a Zork I:

- in Zork III i nomi nello zip sono in maiuscolo e il file della storia c'è due volte (`zork3/DATA/ZORK3.DAT` e `zork3/ZORK3.DAT`), identico byte per byte. Si usa il primo;
- in Zork II c'è anche `zork2/save/zork2.dat`, un salvataggio come in Zork I: non è la storia;
- gli archivi contengono programmi DOS (`frotz.exe`, `_zork2.com`, `_ZORK3.COM`...), che non vengono mai estratti né eseguiti.

Il percorso nello zip si confronta così com'è, maiuscole comprese, perché è scritto in `supported-games.json`.

## 2. Cosa serve nel codice

**Nessuna classe nuova.** Il codice è già generico:

| Parte | Come gestisce un gioco nuovo |
| --- | --- |
| `SupportedGames.kt` | Legge `supported-games.json`: basta aggiungere le due voci |
| `GameImporter`, `ZipEntryReader` | Cercano il percorso scritto nella voce del gioco |
| Interprete (`engine-zmachine`) | Z-Machine v3, la stessa di Zork I: i due giochi partono e rispondono in console |
| `TranslationPack.loadTranslation` | Cerca `translations/<gioco>/objects_it.json` e `input_it.json`; se mancano, la traduzione funziona senza articoli accordati e con i comandi in inglese |
| `GameHelp` | Cerca `translations/<gioco>/help_<lingua>.json`; se manca, niente guida |
| App (libreria, mappa, salvataggi, comandi rapidi) | Usano l'id del gioco, nessun riferimento a Zork I |

Già fatto in questo passo: le due voci in `supported-games.json` (tutti i test passano) e l'estrazione dei testi.

## 3. Risorse da preparare per ogni gioco

| Risorsa | Dove | Chi | Note |
| --- | --- | --- | --- |
| `strings_en.json` | `games/zorkN/catalog/` (fuori da git) | Fatto | `--strings` |
| `zorkN-it.csv` | `games/zorkN/catalog/` (fuori da git) | Fatto | `--export-csv`, da caricare in Google Fogli |
| Bozza con GOOGLETRANSLATE | Google Fogli | Maintainer | Come per Zork I, vedi [Foglio di traduzione](19-foglio-di-traduzione.md) |
| `strings_it.json` | `games/zorkN/catalog/` | Fatto | `--import-csv` di `zorkN-it-rivisto.csv`, dopo la revisione con il contesto |
| `objects_it.json` | `content-pack/.../translations/zorkN/` | Fatto | Genere e numero di ogni oggetto (247 in Zork II, 219 in Zork III) |
| `input_it.json` | `content-pack/.../translations/zorkN/` | Fatto | Quello di Zork I, tenendo solo le parole che il gioco conosce, più le parole proprie del gioco controllate sul dizionario |
| `help_en.json`, `help_it.json` | `content-pack/.../translations/zorkN/` | Fatto | Stessa guida, con esempi e consigli adatti al gioco |
| Glossario | `games/zorkN/catalog/glossario-it.csv` | Assistente | Si eredita quello di Zork I e si aggiungono i nomi nuovi (Wizard of Frobozz, Dungeon Master...) |

## 4. Riuso della traduzione di Zork I

I tre giochi condividono gran parte dei messaggi del parser e delle risposte comuni. Confrontando il testo inglese:

| | Testi uguali a uno già tradotto in Zork I | Caratteri |
| --- | --- | --- |
| Zork II | 597 su 1.758 (34%) | 11.692 su 83.224 (14%) |
| Zork III | 427 su 1.469 (29%) | 8.317 su 75.740 (11%) |

Sono soprattutto frasi brevi ("You can't see any ... here!", "Taken.", i pezzi con l'articolo), quindi un terzo delle righe ma una parte piccola del testo. In revisione questi testi prendono la traduzione già rivista di Zork I, così i tre giochi parlano con le stesse parole. Il foglio per Google Fogli resta uguale a quello di Zork I: la bozza automatica serve per il resto.

## 5. Il flusso

1. Fatto: voci in `supported-games.json`, file della storia in `games/zorkN/story/`, `strings_en.json` e `zorkN-it.csv`.
2. Maintainer: carica `zork2-it.csv` e `zork3-it.csv` in Google Fogli (privati), riempie `bozza` con `=GOOGLETRANSLATE(D2;"en";"it")`, trasforma le formule in valori e scarica i CSV. I file vanno in `games/zork2/catalog/` e `games/zork3/catalog/`, per esempio come `zork2-it-bozza.csv` e `zork3-it-bozza.csv`.
3. Fatto: revisione con il contesto (glossario comune, riuso di Zork I, registro con il "tu", metri) e `--import-csv`. Fatto anche: `objects_it.json`, `input_it.json`, guida (vedi sezione 8).
4. Prova in console, poi sul telefono.

## 6. Come provarli in inglese già adesso

Con questo passo l'app riconosce già i due zip: si importano dalla libreria come Zork I e si giocano in inglese. In console:

```
.\gradlew.bat :tools-extractor:run --args="--play ..\games\zork2\story\zork2.dat"
.\gradlew.bat :tools-extractor:run --args="--play ..\games\zork3\story\zork3.dat"
```

## 7. Revisione e testi recuperati

La bozza è stata rivista riga per riga, con lo stesso metodo di Zork I. Le righe uguali a Zork I prendono la traduzione già rivista; per le altre sono state corrette circa 820 righe di Zork II e 650 di Zork III: registro con il "tu" (la bozza usava spesso il "voi" o l'impersonale), piedi convertiti in metri, nomi del glossario (Dungeon Master, Rompicapo Reale, forziere, sporgenza), pezzi di frase riordinati perché si leggano bene una volta uniti, spazi invisibili (`​`) tolti.

Gli incantesimi del Mago in Zork II cominciano tutti con la F, e così anche in italiano:

| Inglese | Italiano | Inglese | Italiano |
| --- | --- | --- | --- |
| Feeble | Fiacco | Float | Fluttua |
| Fumble | Fiasco | Fireproof | Fuocosicuro |
| Fear | Fifa | Fence | Frontiera |
| Filch | Furto | Fantasize | Fantastica |
| Freeze | Freddo | Fluoresce | Fluorescenza |
| Fall | Frana | Fudge | Fondente |
| Ferment | Fermenta | Fry | Friggi |
| Fierce | Feroce | | |

Frobizz, Frobozzle e Frobnoid restano uguali.

Provando in console, la prima stanza di Zork II era ancora in inglese: l'estrattore non aveva trovato alcuni testi. La scansione del codice finisce dove non riesce più a leggere istruzioni, ma in Zork II e III il testo che segue il codice si legge per un tratto come codice valido. Così i primi testi dell'area dei testi venivano saltati: 4 in Zork II (la stanza iniziale e il tunnel) e 34 in Zork III (la lanterna, il libro, il biglietto del Rompicapo Reale, il Tesoro di Zork, le morti per mano dei grue).

La correzione in `StoryStrings.kt` usa le proprietà degli oggetti: molte puntano a descrizioni, che stanno sempre nell'area dei testi. La più bassa che si legge davvero come testo (subito dopo la fine di un altro testo, comincia con una lettera, parole con le vocali) e che viene dopo l'ultima routine d'azione degli oggetti dice dove inizia l'area. Le routine trovate dopo quel punto erano testo letto come codice e si scartano. Per Zork I il risultato non cambia: gli stessi 1.743 testi.

Ora i testi sono 1.761 per Zork II e 1.502 per Zork III. Le traduzioni dei testi recuperati sono già nei fogli rivisti.

## 8. Oggetti, comandi e guida

- `objects_it.json`: il genere viene dalla parola principale del nome italiano (senza aggettivi davanti come "grande" o "enorme"), con una lista di eccezioni per le parole in -e e per i plurali (voci, rune, macerie sono femminili).
- `input_it.json`: si parte da quello di Zork I e si tengono solo le parole che portano a una parola presente nel dizionario del gioco (circa 130 di Zork I non servono più). Poi si aggiungono gli oggetti propri del gioco: in Zork II la mongolfiera, ATTERRA, gli incantesimi in F, la bacchetta, i libri colorati; in Zork III la fiala, il forziere, la corda, la meridiana, i pannelli, il Dungeon Master. "pronuncia" vale come "say", perché "di" da solo è una preposizione ignorata.
- `help_it.json` e `help_en.json`: la guida di Zork I con esempi del gioco e un consiglio su come dare ordini ai personaggi (il robot, il Dungeon Master).

Provando in console sono venuti fuori due problemi dei fogli rivisti, ora corretti:

- le correzioni passate da un comando della shell avevano le lettere accentate scritte due volte in codifica sbagliata ("Ã¨" invece di "è"), in circa 570 righe; sono state riconvertite;
- le righe fatte solo di spazi avevano `#VALUE!` nella bozza, che compariva nell'inventario; ora la bozza è uguale all'inglese.

Resta da fare, come in Zork I, l'accordo degli aggettivi ("La lampada ora è acceso").
