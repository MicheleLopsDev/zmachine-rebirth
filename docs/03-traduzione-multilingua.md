# Traduzione multilingua

Il gioco non viene modificato: la traduzione avviene **dentro l'interprete**, mentre il gioco stampa il testo. Ogni lingua è una cartella di file, e aggiungerne una non richiede codice.

## 1. Principio: tradurre per indirizzo

La Z-Machine non stampa testo libero. Usa poche istruzioni precise:

| Istruzione | Cosa stampa |
| --- | --- |
| `print`, `print_ret` | Una stringa fissa scritta subito dopo l'istruzione |
| `print_paddr`, `print_addr` | Una stringa fissa che si trova altrove nel file |
| `print_obj` | Il nome breve di un oggetto |
| `print_num` | Un numero |
| `print_char`, `new_line` | Un carattere, un a capo |

Ogni stringa fissa ha un **indirizzo**, sempre uguale per una data release. L'interprete sa quale istruzione sta eseguendo, quindi sa esattamente quale stringa sta stampando e può sostituirla con la traduzione.

## 2. I quattro tipi di traduzione

### Stringhe intere

Le descrizioni delle stanze e la maggior parte dei messaggi sono stringhe intere. Si traducono una per una: indirizzo → testo tradotto.

### Oggetti

Ogni oggetto ha un nome tradotto e i suoi **tratti grammaticali**, descritti in modo generico perché ogni lingua ne usa di diversi:

| Lingua | Tratti tipici |
| --- | --- |
| Italiano | Genere (m/f), numero, forma dell'articolo (il, lo, l') |
| Inglese | Numero, "a" o "an" |
| Tedesco | Genere (m/f/n), numero, caso |
| Francese | Genere, numero, elisione (l'épée) |

Ogni lingua dichiara quali tratti usa e quali forme ne derivano.

### Frasi composte (modelli)

Alcune frasi sono costruite a pezzi, per esempio *stringa "The " + nome oggetto + stringa " is now open."*. L'interprete raccoglie i pezzi fino al punto o all'a capo. La sequenza "stringa A + oggetto + stringa B" diventa la chiave di un **modello** della lingua, che usa i tratti dell'oggetto:

> chiave: stringa A · oggetto · stringa B
> modello italiano: "{articolo determinativo} {nome} ora è apert{o/a/i/e}."

I modelli si scoprono in due modi: dal disassemblaggio, che mostra le stampe consecutive, e giocando.

### Comandi del giocatore

Con il pad a frecce e la barra dei verbi non c'è niente da tradurre: l'app conosce già la parola del dizionario da inviare.

Per il testo libero ogni lingua ha una **mappa dei comandi**:

- verbi e nomi della lingua → parole del dizionario del gioco (troncate a 6 caratteri in v3);
- articoli da ignorare;
- preposizioni da convertire (per l'italiano: con → with, nel/nella → in, sul/sulla → on);
- sinonimi utili ("raccogli" → take).

### Fallback

Ciò che non è tradotto resta nella lingua originale. Il gioco non si blocca mai.

## 3. Struttura di un pacchetto

> Oggi (sessione 8) una traduzione è fatta di tre file: `strings_<lingua>.json` (privato), `objects_<lingua>.json` e `input_<lingua>.json` (nelle risorse dell'app). Vedi [Il gioco tradotto](20-gioco-tradotto.md). La struttura qui sotto è l'obiettivo finale, con mappa, grammatica e modelli di frase.

```
packs/zork1-r<release>-<serial>/
├── manifest.json
├── common/
│   ├── game.json
│   ├── strings-index.json
│   ├── objects.json
│   ├── map.json
│   └── grammar.json
├── it/
│   ├── strings.json
│   ├── objects.json
│   ├── templates.json
│   └── input.json
└── en/
    └── ...
```

- `common/` è uguale per tutte le lingue ed è generato dal [tool di estrazione](04-tool-di-estrazione.md).
- Ogni cartella di lingua contiene solo testo tradotto e regole della lingua.
- Il pacchetto vale per una sola release: release, serial e checksum sono nel `manifest.json`.

## 4. Da dove viene il testo di riferimento

Il testo inglese estratto dal file commerciale **non si pubblica** nel repository. Come riferimento pubblicabile si usa il **sorgente MIT** di Zork I-III: per ogni stringa del file reale si cerca il testo corrispondente nel sorgente, e il traduttore lavora su quello.

## 5. Flusso di lavoro di un traduttore

1. Esegue `tools-extractor --strings` sul proprio file di gioco: ottiene `strings_en.json` con il testo inglese (vedi [Estrazione dei testi](18-estrazione-testi.md)).
2. Prepara una bozza delle stringhe nel [foglio di traduzione](19-foglio-di-traduzione.md), anche con una traduzione automatica (GOOGLETRANSLATE in Google Fogli).
3. Rivede tutto a mano.
4. Compila gli oggetti con nome e tratti grammaticali.
5. Gioca per scoprire e scrivere i modelli delle frasi composte.
6. Compila la mappa dei comandi.

La traduzione automatica serve solo come aiuto per la bozza. Non gira mai dentro l'app, perché darebbe risultati variabili e dipenderebbe da librerie non open source.

## 6. Limiti noti

- Un pacchetto vale per una sola release; per un'altra release servono nuovi indirizzi (le traduzioni si possono riportare per somiglianza di testo).
- Le frasi composte non ancora coperte da un modello escono tradotte a pezzi finché qualcuno non scrive il modello.
- Le parole del giocatore che il gioco ripete (per esempio "Non conosco la parola ...") vengono mostrate come scritte.
