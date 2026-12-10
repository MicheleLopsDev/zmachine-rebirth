# Migliorie per il giocatore

*Analisi scritta e in parte implementata il 10 dicembre 2026 su richiesta del maintainer: "pensa a cosa può essere utile al giocatore senza stravolgere il software".*

Zork I funziona sul telefono. Prima di passare alle altre versioni, ecco piccole migliorie che rendono più comodo giocare. Nessuna cambia il gioco (stanze, enigmi, punteggio) né l'aspetto generale dell'app: sono aggiunte alla schermata di partita o alle impostazioni. Il tema e i caratteri sono in un documento a parte: [Tema e caratteri](22-tema-e-caratteri.md).

Il maintainer sceglie quali fare. Per ognuna: cosa fa, pro, contro, lavoro.

## 1. Elenco

| N. | Miglioria | Cosa fa | Pro | Contro | Lavoro |
| --- | --- | --- | --- | --- | --- |
| 1 | Tastiera senza correzione automatica | Il campo del comando non corregge le parole e non mette la maiuscola iniziale | La tastiera oggi può cambiare "prendi lampada" o "apri" in altre parole; si scrive più in fretta | Nessuno vero: i suggerimenti della tastiera spariscono, ma per i comandi di Zork servono poco | Molto poco: due parametri di `KeyboardOptions` |
| 2 | Comandi evidenziati | Le righe scritte dal giocatore (quelle che iniziano con `>`) hanno un altro colore o il grassetto | Si ritrova subito cosa si è scritto, scorrendo indietro | Un colore in più da scegliere nel tema | Poco: si colora il testo con `AnnotatedString` riga per riga |
| 3 | Schermo sempre acceso durante la partita | Il telefono non si spegne mentre si legge o si pensa | Zork si gioca pensando: oggi lo schermo si spegne a metà di una descrizione | Consuma un po' più batteria; vale solo nella schermata di partita, non nella libreria | Poco: `keepScreenOn` sulla vista, o un'opzione nelle impostazioni |
| 4 | Comandi precedenti | Un pulsante "↑" rimette nel campo il comando precedente (premuto più volte, quelli prima) | Per ripetere o correggere un comando lungo senza riscriverlo | Un pulsante in più accanto a "Invia" | Poco: un elenco dei comandi della partita in memoria |
| 5 | Testo selezionabile | Si può tenere premuto sul testo per selezionarlo e copiarlo | Per copiare un indizio, o mandare un pezzo di partita a un amico | Con un testo molto lungo la selezione può essere lenta | Molto poco: `SelectionContainer` di foundation |
| 6 | Schermata Informazioni | Versione dell'app, licenza GPLv3, crediti e licenze dei caratteri, avviso sui marchi di Zork | **Serve comunque**: l'OFL chiede di distribuire la licenza con i caratteri, e la GPL di indicare dove sta il codice | Una schermata in più | Poco: testi in JSON, la stessa idea della guida `aiuto` |
| 7 | Comandi rapidi | Una riga di pulsanti sopra la tastiera (guarda, inventario, nord, sud, est, ovest, su, giù...) che scrivono il comando nel campo | Su telefono si scrive meno; utile soprattutto per le direzioni | Toglie spazio al testo; è un passo verso la [modalità migliorata](08-modalita-di-gioco.md) (pad e barra dei verbi). Si propone disattivata all'inizio, attivabile dalle impostazioni | Medio: elenco dei comandi in JSON per lingua, pulsanti che scorrono in orizzontale |
| 8 | Annulla l'ultima mossa | Pulsante "Annulla" che riporta la partita a prima dell'ultimo comando | In Zork si muore facilmente o si perde un oggetto per sbaglio | Cambia la difficoltà rispetto all'originale: per [Modalità di gioco](08-modalita-di-gioco.md) l'undo appartiene alla modalità migliorata; occupa memoria per gli stati salvati | Medio: si tiene lo stato Quetzal di prima di ogni comando (oggi lo scriviamo già per il salvataggio automatico) e il testo di allora |
| 9 | Trascrizione più leggera | Si tengono a schermo solo le ultime 2.000 righe circa | Partite molto lunghe restano fluide; il salvataggio automatico resta piccolo | Le righe più vecchie non si rivedono più | Poco, ma conviene solo se nelle prove si nota lentezza |
| 10 | Più spazi di salvataggio | `save` chiede uno spazio (1, 2, 3...) con data e stanza | Si possono tenere più punti della partita | Già previsto nella fase 9; cambia il dialogo dei salvataggi | Medio |

## 2. Proposta

- **Subito, insieme a tema e caratteri**: 1, 2, 3, 5 e 6. Sono piccole, non cambiano il modo di giocare e la 6 serve per le licenze dei caratteri.
- **Subito se il maintainer le vuole**: 4 (comandi precedenti), piccola e comoda.
- **Dopo, con la modalità migliorata**: 7 e 8, perché sono aiuti al giocatore e lì hanno il loro posto.
- **Solo se serve**: 9, se le partite lunghe rallentano.
- **Con la fase 9**: 10.

### Scelta del maintainer

Il 10 dicembre 2026 il maintainer ha accettato la proposta ("sì, mi piace"). Fatte: 1, 2, 3, 4, 5 e 6. La 7 è stata fatta subito dopo, come pannello che si apre con "+": vedi [Comandi rapidi](24-comandi-rapidi.md). Restano per dopo 8, 9 e 10.

Dettagli dell'implementazione:

- **1**: `KeyboardOptions(capitalization = None, autoCorrectEnabled = false)`. Alcune tastiere mostrano comunque i suggerimenti sopra i tasti, ma non cambiano più le parole da sole.
- **2**: i comandi sono in grassetto e nel colore `command` del tema (ruggine sul chiaro, azzurro sullo scuro), controllato anche lui dal test del contrasto.
- **3**: `Modifier.keepScreenOn()` di Compose sulla schermata di partita, senza opzione: appena si torna alla libreria lo schermo si spegne di nuovo come sempre.
- **4**: il pulsante "↑" sta tra il campo del comando e "Invia". I comandi si ricavano anche dal testo salvato, quindi si ritrovano dopo aver riaperto l'app.
- **5**: `SelectionContainer` intorno al testo della partita.
- **6**: dalle Impostazioni, pulsante **Informazioni**: versione, GPLv3, codice sorgente, avviso sui marchi, e per ogni carattere autore, licenza, fonte e testo completo dell'OFL.

## 3. Effetti sul codice

- 1, 2, 3, 4, 5: solo `GameScreen.kt` e, per i testi, `ui-it.json`. Per la 2 serve anche un colore in `themes.json`; per la 3, se la si vuole come opzione, una riga in `ReadingSettings`.
- 6: una nuova `AboutScreen.kt` con i testi in `about-it.json` e i crediti presi da `fonts.json`.
- 7: `quick-commands-it.json` e `quick-commands-en.json`, letti come la guida.
- 8: `ZMachine` resta com'è (ha già `autosave()` e `resume()`); la pila degli stati sta in `GameScreen` o in una piccola classe `UndoHistory`.
- Il motore e i pacchetti di contenuto non cambiano per nessuna delle migliorie da 1 a 7.

## 4. Classi e risorse (implementate dall'assistente)

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:shared-ui` | `GameScreen.kt` | Tastiera senza correzione, schermo acceso, testo selezionabile, pulsante "↑" | Facile |
| 2 | `:shared-ui` | `TranscriptText.kt` | Dal testo della partita a `AnnotatedString`, con le righe `>` evidenziate | Facile |
| 3 | `:shared-ui` | `CommandHistory.kt` | Elenco dei comandi della partita; "precedente" e "successivo" | Facile |
| 4 | `:shared-ui` | `AboutScreen.kt`, `resources/about-it.json` e `resources/licenses/OFL-*.txt` | Versione, licenze, crediti dei caratteri, avviso sui marchi | Facile |
| 5 | Test | `TranscriptTextTest.kt`, `CommandHistoryTest.kt` | Righe evidenziate giuste; storia dei comandi vuota, piena, ai bordi | Facile |

`CommandHistory` e `TranscriptText` sono Kotlin puro con test: buoni esempi da leggere per chi inizia.
