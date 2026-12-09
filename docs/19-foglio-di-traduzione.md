# Sessione 7: il foglio di traduzione

Per tradurre non serve modificare il JSON a mano. I tool trasformano `strings_en.json` in un **foglio CSV**, una riga per testo, da aprire in Google Fogli, LibreOffice Calc o Excel. Il foglio tradotto si rilegge e diventa `strings_<lingua>.json`.

## 1. Il flusso

1. Estrai i testi: `--strings` (vedi [Estrazione dei testi](18-estrazione-testi.md)).
2. Crea il foglio:
   ```
   .\gradlew.bat :tools-extractor:run --args="--export-csv ..\games\zork1\catalog\strings_en.json ..\games\zork1\catalog\zork1-it.csv"
   ```
3. In Google Fogli: *File → Importa → Carica*, scegli il CSV, separatore **virgola**, e togli la spunta a *Converti testo in numeri, date e formule*. Il foglio resta privato nel tuo Drive: contiene il testo del gioco commerciale e non va condiviso pubblicamente.
4. Nella colonna `bozza` scrivi in F2 `=GOOGLETRANSLATE(D2;"en";"it")` e trascinala in basso (con la lingua italiana di Fogli il separatore è `;`). Al posto di `"it"` va il codice della tua lingua: `"es"`, `"fr"`, `"de"`...
5. Rivedi la bozza e scrivi la versione corretta nella colonna `traduzione`. Usa il `contesto`: Google Translate non lo vede.
6. Prima di scaricare, trasforma la colonna `bozza` da formule a testo: selezionala, *Copia*, poi *Incolla speciale → Solo valori*. Poi *File → Scarica → CSV*.
7. Rileggi il foglio:
   ```
   .\gradlew.bat :tools-extractor:run --args="--import-csv ..\games\zork1\catalog\strings_en.json ..\games\zork1\catalog\zork1-it.csv it ..\games\zork1\catalog\strings_it.json"
   ```
   Il comando dice quanti testi sono rivisti, quanti hanno solo la bozza e quanti sono rimasti in inglese.

## 2. Le colonne

| Colonna | Contenuto | Si modifica? |
| --- | --- | --- |
| `indirizzo` | La chiave che collega il testo all'originale, con `#` davanti perché il foglio non lo scambi per un numero | No |
| `tipo` | `object`, `print`, `print_ret`, `high` (vedi [Estrazione dei testi](18-estrazione-testi.md#2-il-formato-del-file)) | No |
| `oggetto` | Numero dell'oggetto, solo per i nomi | No |
| `inglese` | Il testo originale | No |
| `contesto` | Cosa c'è intorno al testo (vedi sotto) | No |
| `bozza` | La traduzione automatica | Sì |
| `traduzione` | La traduzione rivista | Sì |

Alla rilettura vale `traduzione`; se è vuota vale `bozza`; se è vuota anche quella, il testo resta in inglese. Contano solo `indirizzo`, `bozza` e `traduzione`: l'ordine delle righe e le altre colonne non vengono lette.

## 3. Il contesto

| Tipo di testo | Esempio di contesto | Cosa vuol dire |
| --- | --- | --- |
| Pezzo di frase | `{QUESTO} + <oggetto> + [ is rudely awakened.]` | Il testo da tradurre è seguito dal nome di un oggetto e da un altro pezzo |
| Messaggio con a capo | `{QUESTO} + <a capo>` | Frase intera |
| Testo lungo | `testo di: basket` | Il testo è una proprietà dell'oggetto, per esempio la sua descrizione |
| Nome | `nome di stanza`, `nome di oggetto, all'inizio in: Kitchen` | Stanza oppure oggetto e dove si trova a inizio partita |

Segnaposto: `<oggetto>` nome di un oggetto, `<numero>` un numero, `<parola del giocatore>` una parola scritta dal giocatore, `<testo>` un testo scelto mentre si gioca, `<routine>` una routine che può stampare altro, `<a capo>` fine riga. Tra parentesi quadre ci sono i testi vicini, accorciati a 40 caratteri.

## 4. Regole per tradurre

- Spazi e a capo all'inizio e alla fine si rimettono da soli, come nell'originale: Google Translate li perde, ma `" is open."` resta `" è aperto."`.
- Non tradurre i segnaposto e non unire due righe: ogni pezzo resta nella sua riga.
- I nomi degli oggetti si scrivono senza articolo. Genere e numero si indicheranno in `objects.json`.
- I pezzi come `The ` + `<oggetto>` saranno sistemati dai modelli di frase: nella prima versione basta una traduzione letterale.

## 5. Revisione con il contesto

Dopo l'importazione l'assistente rilegge `strings_it.json` insieme al contesto completo (routine, oggetti, stanze) e corregge genere, articoli, frasi spezzate e coerenza dei termini. I nomi ricorrenti (stanze, grue, zorkmid, thief) vanno fissati prima in un glossario.

## 6. Classi e test

| Elemento | Modulo | Cosa fa |
| --- | --- | --- |
| `StoryString.context`, contesto in `StoryStrings.kt` | engine | Testi vicini nella stessa routine, proprietà degli oggetti, stanze |
| `CatalogString.context` | content-pack | Il contesto salvato anche in `strings_en.json` |
| `TranslationSheet.kt`: `writeSheet`, `readSheet`, `keepSpaces` | tools-extractor | Scrittura e lettura del CSV con Apache Commons CSV 1.14.1 |
| `--export-csv`, `--import-csv` in `Main.kt` | tools-extractor | I due comandi |
| `TranslationSheetTest` (4 test) | tools-extractor | Intestazione, virgolette e a capo, priorità traduzione/bozza/inglese, spazi |
| `ZorkOneStringsTest` | content-pack | Ora controlla anche il contesto di "West of House", "The " e di un testo dell'oggetto basket |
