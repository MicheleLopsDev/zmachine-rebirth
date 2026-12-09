# Sessione 6: estrazione dei testi e nuove lingue

Questa sessione aggiunge ai tool un comando pubblico per estrarre tutti i testi di una storia in un file JSON. Chiunque abbia il proprio file del gioco può generarlo e partire da lì per tradurre in qualsiasi lingua: italiano, spagnolo, francese e così via.

## 1. Il comando

```
tools-extractor --strings <zip o file della storia> <file .json>
```

Da Android Studio, nella configurazione di avvio di `:tools-extractor`, oppure da terminale nella cartella del progetto:

```
.\gradlew.bat :tools-extractor:run --args="--strings ..\games\zork1\story\zork1.dat ..\games\zork1\catalog\strings_en.json"
```

Il percorso è relativo alla cartella `tools-extractor`, da cui Gradle lancia il programma. Il file va tenuto in `games/`, che git ignora, perché contiene il testo del gioco commerciale. Il gioco viene prima verificato come nell'importazione (SHA-256 e header): l'estrazione funziona solo sulle versioni supportate, perché gli indirizzi devono combaciare con quelli dei pacchetti di traduzione.

Alla fine il comando stampa un riepilogo. Per Zork I release 88:

| Tipo | Quanti |
| --- | --- |
| `object` | 247 |
| `print` | 598 |
| `print_ret` | 513 |
| `high` | 385 |
| Totale | 1.743 (1.519 testi diversi) |
| Parole | circa 13.800 |
| Caratteri | circa 74.000 |

## 2. Il formato del file

```json
{
    "game": "zork1",
    "release": 88,
    "serial": "840726",
    "checksum": "a129",
    "language": "en",
    "strings": [
        { "address": "1c1f", "kind": "object", "text": "West of House", "objectNumber": 180, "context": "nome di stanza" },
        { "address": "5ffc", "kind": "print", "text": "Nothing happens." },
        { "address": "600b", "kind": "print", "text": "I don't know the word \"" }
    ]
}
```

| Campo | Significato |
| --- | --- |
| `game`, `release`, `serial`, `checksum` | La versione esatta da cui viene il file: una traduzione vale solo per questa |
| `language` | Codice della lingua: `en` per il file estratto, `it`, `es`, `fr`... per le traduzioni |
| `address` | Indirizzo esadecimale del testo nel file della storia: è la chiave che collega traduzione e originale |
| `kind` | Dove si trova il testo (vedi sotto) |
| `text` | Il testo |
| `objectNumber` | Solo per i nomi degli oggetti e delle stanze |
| `context` | Aiuto per chi traduce, aggiunto nella sessione 7 (vedi [Foglio di traduzione](19-foglio-di-traduzione.md#3-il-contesto)) |

I quattro tipi:

| `kind` | Da dove viene | Cosa aspettarsi |
| --- | --- | --- |
| `object` | Nome breve di un oggetto o di una stanza | Una o poche parole, senza articolo: "brass lantern", "West of House" |
| `print` | Testo scritto nel codice dopo l'istruzione `print` | Spesso un **pezzo di frase** che il gioco completa con un nome di oggetto o un altro testo |
| `print_ret` | Testo dopo `print_ret`: il gioco va a capo e finisce lì | Di solito un messaggio intero |
| `high` | Area dei testi dopo il codice, stampata con `print_paddr` | Descrizioni lunghe delle stanze e messaggi importanti |

## 3. Come funziona l'estrazione

- `extractStrings` (motore, `StoryStrings.kt`) legge i nomi degli oggetti, poi percorre il codice routine per routine con `decodeInstruction` (`Disassembler.kt`) e infine l'area dei testi.
- Le routine sono una dopo l'altra dalla memoria alta, a indirizzi pari. Una routine finisce dopo un return o un salto quando nessun ramo punta più avanti.
- Il compilatore di Infocom lascia a volte codice non raggiungibile dopo un return: se dopo un return non inizia una routine valida, la lettura continua.
- Il codice finisce quando le istruzioni arriverebbero oltre la fine del file: da quel punto inizia l'area dei testi, che si legge un testo dopo l'altro.
- `buildCatalog` e `catalogToJson` (content-pack, `StringCatalog.kt`) scrivono il JSON con kotlinx.serialization.

## 4. Come aggiungere una lingua

1. Procurati la versione supportata del gioco ([Giochi supportati](09-giochi-supportati.md)) e mettila in `games/`.
2. Lancia `--strings` e ottieni `strings_en.json`.
3. Il modo più comodo è il [foglio di traduzione](19-foglio-di-traduzione.md). In alternativa copialo in `strings_<lingua>.json` (per esempio `strings_es.json`) e cambia `"language"`.
4. Traduci solo i campi `"text"`. Non toccare `address`, `kind` e `objectNumber`.
5. Lascia invariato un testo che non vuoi o non sai ancora tradurre: l'interprete mostrerà l'originale.

Regole pratiche:

- Conserva spazi iniziali e finali e gli a capo (`\n`) dei pezzi di frase: servono a unirli al resto.
- Per i nomi degli oggetti scrivi solo il nome, senza articolo. Genere, numero e articolo si indicheranno in `objects.json` (vedi [Traduzione multilingua](03-traduzione-multilingua.md)).
- I pezzi di frase (`print` che finiscono con uno spazio o con una virgoletta) si tradurranno meglio con i modelli di frase in `templates.json`: nella prima bozza basta tradurli in modo letterale.

## 5. Cosa manca

- L'interprete non usa ancora i file tradotti: la sostituzione per indirizzo arriva nella prossima sessione.
- `objects.json`, `templates.json` e `input.json` non hanno ancora un formato fissato.
- Se le traduzioni si possano pubblicare nel repository è una decisione aperta (vedi [Licenze e marchi](05-licenze-e-marchi.md)); per ora restano in locale.

## 6. Classi e test

| Elemento | Modulo | Cosa fa |
| --- | --- | --- |
| `Disassembler.kt`: `decodeInstruction`, `Instruction`, `OperandCount` | engine | Legge un'istruzione v3 senza eseguirla: operandi, risultato, rami, testo |
| `StoryStrings.kt`: `extractStrings`, `StoryString`, `StringKind` | engine | Trova tutti i testi della storia |
| `StringCatalog.kt`: `StringCatalog`, `CatalogString`, `buildCatalog`, `catalogToJson`, `catalogFromJson` | content-pack | Il file `strings_<lingua>.json` |
| `--strings` in `Main.kt` | tools-extractor | Il comando pubblico con il riepilogo |
| `DisassemblerTest` (5 test) | engine | print, jump, je, ramo che fa return, call |
| `StringCatalogTest` (2 test) | content-pack | Scrittura e rilettura del JSON |
| `ZorkOneStringsTest` (1 test) | content-pack | Conteggi esatti su Zork I r88; gira solo con lo zip in `local.properties` |
