# Sessione 8: il gioco tradotto

Con questa sessione l'interprete usa la traduzione: i testi del gioco escono nella lingua scelta, gli articoli si accordano al nome dell'oggetto e i comandi si possono scrivere in italiano. Quello che non è tradotto resta in inglese.

## 1. I tre file di una traduzione

| File | Cosa contiene | Dove sta |
| --- | --- | --- |
| `strings_<lingua>.json` | I testi del gioco tradotti, per indirizzo (vedi [Estrazione dei testi](18-estrazione-testi.md)) | Solo sul computer o sul telefono di chi gioca: contiene testo del gioco commerciale |
| `objects_<lingua>.json` | Il genere di ogni oggetto, per numero | Nel repository, in `content-pack/src/commonMain/resources/translations/<gioco>/` |
| `input_<lingua>.json` | Le parole del giocatore e le parole inglesi corrispondenti | Nel repository, nella stessa cartella |

`objects` e `input` non contengono testo del gioco, quindi si pubblicano e finiscono dentro l'app. Chi aggiunge una lingua li propone con una pull request; `strings_<lingua>.json` resta privato e ognuno lo crea con i tool dal proprio file del gioco.

Se `objects` o `input` di una lingua mancano, la traduzione funziona lo stesso: gli articoli restano come li ha scritti il traduttore e i comandi vanno scritti in inglese.

## 2. I testi

L'interprete, prima di stampare un testo, cerca il suo indirizzo nella traduzione:

| Istruzione | Indirizzo cercato |
| --- | --- |
| `print`, `print_ret` | Dove inizia il testo, subito dopo l'istruzione |
| `print_paddr` | L'indirizzo compresso moltiplicato per 2 |
| `print_addr` | L'indirizzo dato |
| `print_obj` e riga di stato | Dove inizia il nome breve dell'oggetto |

Sono gli stessi indirizzi di `strings_en.json`. Se l'indirizzo non c'è, si stampa l'originale.

## 3. Gli articoli

Il gioco compone molte frasi a pezzi: `"Il "` + nome dell'oggetto + `" è chiuso."`. Il traduttore non sa quale oggetto arriverà, quindi scrive un articolo qualsiasi. Prima di stampare il nome di un oggetto l'interprete guarda la parola appena scritta: se è un articolo, la cambia secondo il genere dell'oggetto e la prima lettera del nome.

- Articoli determinativi: il, lo, l', la, i, gli, le.
- Preposizioni articolate con di, a, da, in, su: del, allo, dall', nella, sugli...
- Articoli indeterminativi: un, uno, un', una. Al plurale si lascia quello scritto.
- La maiuscola resta: `"Il "` + lampada diventa `"La lampada"`.

`objects_it.json`:

```json
{
  "game": "zork1",
  "language": "it",
  "objects": { "84": "f", "112": "mp" }
}
```

I valori sono `m`, `f`, `mp` (maschile plurale) e `fp` (femminile plurale). Un oggetto che non c'è è maschile singolare.

Non si accordano ancora gli aggettivi dopo il nome (`"è chiuso"` per un oggetto femminile): servono i modelli di frase (vedi [Traduzione multilingua](03-traduzione-multilingua.md)).

## 4. I comandi

Il comando del giocatore viene tradotto in inglese prima di arrivare al gioco: `apri la cassetta` diventa `open mailbox`.

1. Tutto in minuscolo e senza accenti (il dizionario del gioco non li ha); l'apostrofo separa (`l'uovo` diventa `l uovo`); virgola e punto diventano parole a sé.
2. Se il comando è una sola parola, si usa la tabella `alone`: `e` da sola è `east`, in una frase è `and`.
3. Si tolgono le parole in `ignore` (articoli e alcune preposizioni).
4. Si cercano le parole in `words`, prima le chiavi di più parole: `guarda sotto` vince su `guarda`.
5. Le parole sconosciute passano come sono: i comandi in inglese funzionano ancora.

`input_it.json`:

```json
{
  "game": "zork1",
  "language": "it",
  "ignore": ["il", "la", "di"],
  "alone": { "e": "east", "i": "inventory" },
  "words": {
    "apri": "open",
    "cassetta": "mailbox",
    "porta legno": "wooden door"
  }
}
```

Le chiavi si scrivono in minuscolo, senza accenti e senza le parole di `ignore`: `porta legno` vale anche per "porta di legno". In italiano l'aggettivo viene dopo il nome, in inglese prima: per questo le coppie nome e aggettivo si scrivono come chiavi di due parole.

Scelte fatte per Zork I (si cambiano nel file):

- `s` da sola è *sud*; per rispondere sì si scrive `si` o `sì`.
- `no` da sola è *no*; per nord-ovest si scrive `nordovest`.
- `vara` e `approda` sono `launch` e `land`.

## 5. Nell'app

- Nella libreria il pulsante **Importa una traduzione** accetta un `strings_<lingua>.json`. Viene installato solo se è per un gioco già installato e per la stessa release e serial; finisce in `library/<id>/strings_<lingua>.json`.
- La lingua dell'app è l'italiano: se c'è `strings_it.json` il gioco esce in italiano, altrimenti in inglese.
- Una partita salvata in inglese si riprende anche in italiano: i salvataggi contengono lo stato del gioco, non il testo.

## 6. La guida "aiuto"

Scrivendo `aiuto` (o `help`) compare una guida con i comandi principali, le direzioni e le cose utili da sapere. La guida è nella lingua in cui si gioca: in italiano con la traduzione installata, in inglese (`help_en.json`) senza. La mostra l'app: il gioco non vede il comando e non conta una mossa. Funziona anche in console con `--play` e una traduzione.

Il testo sta in `content-pack/src/commonMain/resources/translations/<gioco>/help_<lingua>.json`, insieme a `objects` e `input`:

```json
{
  "game": "zork1",
  "language": "it",
  "command": "aiuto",
  "sections": [
    { "title": "Movimento", "lines": ["nord (n), sud (s), est (e), ovest (o)"] }
  ]
}
```

`command` è la parola che apre la guida in quella lingua (per lo spagnolo, per esempio, `ayuda`). Non contiene testo del gioco, quindi sta nel repository.

## 7. In console

```
.\gradlew.bat :tools-extractor:run --args="--play ..\games\zork1\story\zork1.dat ..\games\zork1\catalog\strings_it.json"
```

Senza il secondo file si gioca in inglese, come prima.

## 8. Classi

| Classe o file | Modulo | Cosa fa |
| --- | --- | --- |
| `Translation`, `Gender` | engine-zmachine | Testi per indirizzo, genere degli oggetti, mappa dei comandi |
| `CommandMap` | engine-zmachine | Traduce il comando del giocatore in inglese |
| `ItalianArticles.kt` | engine-zmachine | Accorda l'articolo prima del nome di un oggetto |
| `ZMachine`, `Opcodes.kt` | engine-zmachine | Usano la traduzione in stampa, riga di stato e comandi |
| `TranslationPack.kt` | content-pack | Legge `objects` e `input`, controlla la versione, costruisce la `Translation` |
| `GameLibrary` | content-pack | `installTranslation` e `readTranslation` |
| `GameHelp` | content-pack | Legge `help_<lingua>.json` e riconosce il comando di aiuto |
| `LibraryScreen`, `App`, `GameScreen` | shared-ui | Pulsante di importazione e partita tradotta |

## 9. Ancora da fare

- Accordo degli aggettivi e delle frasi composte (modelli di frase).
- Scelta della lingua dalle impostazioni, anche per giocare in inglese con la traduzione installata.
- Le parole del giocatore che il gioco ripete escono in inglese se sono state tradotte (per esempio "Non conosco la parola").
