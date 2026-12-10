# Oggetti evidenziati e ipertesto

*Analisi scritta e implementata il 10 dicembre 2026 su richiesta del maintainer: "le parole chiave colorate tipo un ipertesto per dargli maggiore enfasi, oppure in corsivo". Scelte del maintainer: evidenziare gli oggetti, con colore **e** corsivo vero (file Italic dei caratteri), e renderli toccabili.*

**Obiettivo**: nel testo della partita i nomi degli oggetti (cassetta, volantino, lanterna, spada...) sono colorati e in corsivo. Toccandone uno, la sua parola va nel campo del comando: "Prendi…" dal pannello + e poi un tocco su "lanterna" diventa `prendi lanterna`.

## 1. Come il gioco scrive gli oggetti

Prova fatta con Zork I (release 88) marcando i nomi:

```
There is a [small mailbox] here.
>open mailbox
Opening the [small mailbox] reveals a [leaflet].
>enter
Kitchen
... On the table is an elongated brown sack, smelling of hot peppers.
A bottle is sitting on the table.
The [glass bottle] contains:
  A [quantity of water]
```

- Quando il gioco usa l'istruzione `print_obj`, l'interprete sa con certezza che sta scrivendo il nome di un oggetto (tra parentesi quadre sopra).
- Molti oggetti però compaiono dentro descrizioni già scritte ("an elongated brown sack", "A bottle is sitting"): lì il nome non passa da `print_obj` e l'interprete vede solo testo.
- Anche le stanze sono oggetti ("Kitchen"), ma non vanno evidenziate: non si prendono né si aprono.

## 2. Come si riconoscono

Due passi, tutti nell'interprete (`:engine-zmachine`), che restituisce il testo già marcato:

1. **`print_obj`**: il nome si marca sempre, tranne per le stanze. Una stanza si riconosce perché ha lo stesso genitore della stanza in cui si trova il giocatore (in Zork tutte le stanze stanno sotto un unico oggetto "Rooms").
2. **Descrizioni**: dopo ogni comando l'interprete prende gli oggetti **presenti nella stanza** (anche dentro altri oggetti e quelli che il giocatore porta con sé) e cerca nel testo nuovo le loro parole:
   - il nome intero tradotto ("sacco marrone");
   - i nomi con cui il giocatore può chiamarli. Si ricavano dalla traduzione dei comandi: l'ultima parola del nome inglese è il sostantivo ("brown sack" → "sack"), e in `input_it.json` le parole italiane che diventano "sack" sono "sacco". Così "lanterna" e "lampada" valgono entrambe per la lanterna.

Prova sulla cucina e sul soggiorno: le parole trovate sono sacco, bottiglia, acqua, tavolo, aglio, pranzo, teca, spada, lanterna, lampada, tappeto, botola, porta. Senza traduzione si usa direttamente il sostantivo inglese.

Limiti accettati:
- si guarda solo il testo nuovo e solo gli oggetti presenti: niente oggetti di altre stanze evidenziati per caso;
- una parola diversa da quelle dei comandi non si riconosce ("sacchetto" se il comando è solo "sacco");
- un oggetto nascosto nella stanza (la botola sotto il tappeto) si evidenzia solo se il testo lo nomina, quindi non rivela nulla.

## 3. Il formato nel testo

Ogni oggetto è racchiuso da tre caratteri invisibili dell'area "uso privato" di Unicode, che nessun gioco usa:

```
U+E000 testo mostrato U+E002 parola da scrivere nel campo U+E001
```

Per esempio `piccola cassetta postale` con la parola `cassetta`. La parola da scrivere è sempre una che il gioco capisce: il nome intero spesso no ("piccola" non è nel vocabolario dei comandi).

I marcatori restano nel testo salvato con il salvataggio automatico, quindi anche riaprendo l'app gli oggetti restano evidenziati e toccabili. Un salvataggio vecchio, senza marcatori, si legge come prima.

L'interprete marca solo se glielo si chiede (`markObjectNames = true`): i tool in console e i test vedono il testo pulito.

## 4. Aspetto e tocco

- **Colore**: una terza tinta del tema, `objectName` in `themes.json`, diversa da quella dei comandi e controllata dal test del contrasto (almeno 4,5:1). Proposta: verde petrolio `#0B6E6E` sul chiaro, lilla `#C792EA` sullo scuro.
- **Corsivo vero**: si aggiungono i file Italic e BoldItalic dei cinque caratteri (stesse licenze OFL e stessi repository, circa 2 MB). Con il grassetto attivo si usa il BoldItalic.
- **Tocco**: con le annotazioni di link di Compose (`LinkAnnotation.Clickable`), che funzionano anche nel testo selezionabile. La parola si aggiunge in fondo al campo, con uno spazio se serve, e si apre la tastiera. Non parte nessun comando: si sceglie il verbo con il pannello + o scrivendolo.

## 5. Lista di classi e risorse

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:engine-zmachine` | `ObjectMarks.kt` | Marcatori, funzione che marca le parole degli oggetti presenti nel testo nuovo (senza toccare le parti già marcate), funzione che legge un testo marcato | Media |
| 2 | `:engine-zmachine` | `ZMachine.kt` | `markObjectNames`; `print_obj` marca il nome se non è una stanza; `takeOutput()` marca le parole degli oggetti presenti | Media |
| 3 | `:engine-zmachine` | `CommandMap.kt` | `wordsFor(inglese)`: le parole italiane che diventano quella inglese | Facile |
| 4 | `:shared-ui` | `TranscriptText.kt` | Il testo con comandi evidenziati, oggetti colorati, in corsivo e toccabili, senza i marcatori | Media |
| 5 | `:shared-ui` | `GameFonts.kt` | Anche i file Italic e BoldItalic | Facile |
| 6 | `:shared-ui` | `GameScreen.kt` | Accende `markObjectNames`; il tocco aggiunge la parola al campo | Facile |
| 7 | `:shared-ui` | `themes.json`, `Palette.kt` | Colore `objectName` per i due temi | Facile |
| 8 | Test | `ObjectMarksTest`, `CommandMapTest`, `TranscriptTextTest`, `PaletteTest`, prova su Zork I in `ZorkOnePlayTest` | Marcatura e lettura, parole inverse, oggetti in cucina e soggiorno, stanze non marcate, contrasto | Media |

Il maintainer ha scelto di non scrivere classi per ora: le implementa l'assistente.

## 6. Implementazione

- Prova con Zork I in italiano (cucina e soggiorno): sono marcati cassetta, volantino, porta, tavolo, sacco marrone, bottiglia, quantità d'acqua, teca dei trofei, tappeto, spada, lanterna, botola; le stanze no.
- Parola per il campo: quella dei comandi che compare nel nome ("volantino" e non "opuscolo"), oppure il nome stesso se il gioco lo capisce ("botola"), altrimenti la più corta.
- `gameText` in `TranscriptText.kt` sostituisce `highlightCommands`: anche l'anteprima delle Impostazioni mostra un oggetto evidenziato.
- Con i file Italic e BoldItalic l'APK di debug pesa circa 11,8 MB.
- Aprendo il pannello + o la tastiera il testo resta in fondo: si segue `scrollState.maxValue` invece del solo testo.
- Provata sull'emulatore: oggetti colorati e in corsivo vero (Literata grassetto corsivo), "Prendi…" e un tocco su "sacco marrone" scrivono `prendi sacco`, gli oggetti restano evidenziati riaprendo l'app.
- Test: `ObjectMarksTest` (6), due in `CommandMapTest`, uno in `ZorkOnePlayTest` sul file vero, due nuovi in `TranscriptTextTest`; 114 in tutto il progetto.

