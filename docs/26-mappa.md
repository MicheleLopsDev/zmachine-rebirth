# Comando mappa

*Analisi scritta e implementata il 10 dicembre 2026 su richiesta del maintainer: "un comando mappa che disegni in ASCII il percorso dell'eroe e metta un + dove si trova".*

È l'automap previsto per la [modalità migliorata](08-modalita-di-gioco.md), in una forma semplice: testo, nessuna grafica.

## 1. Da dove vengono i dati

Le uscite delle stanze stanno nelle proprietà degli oggetti stanza, in un formato del compilatore che l'estrattore non legge ancora (fase 5 in [Architettura](02-architettura.md)), e molte dipendono da condizioni (una porta chiusa, una finestra). Leggerle mostrerebbe anche stanze mai viste. Per questo la mappa si **costruisce giocando**, come su un quaderno:

- l'interprete sa sempre in che stanza è il giocatore (la variabile globale 0, la stessa della riga di stato);
- dopo ogni comando l'app guarda se la stanza è cambiata. Se sì, e il comando era una direzione (`nord`, `n`, `vai a nord`, `su`, `entra`...), registra il passaggio: *da stanza A, verso nord, a stanza B*;
- la direzione si riconosce dal comando già tradotto in inglese da `CommandMap` (`north`, `ne`, `up`, `in`...), quindi funziona in italiano, in inglese e con le abbreviazioni;
- un cambio di stanza senza direzione (preghiera, teletrasporto, morte) registra la stanza nuova senza collegamento.

Si vedono **solo le stanze visitate** e i passaggi fatti: la mappa non rivela nulla che il giocatore non sappia già.

## 2. Il disegno

Esempio con la stanza attuale al centro, segnata con `+`:

```
        [1]
         |
[4]-----[+]-----[2]
         |
        [3]^

 +  Cucina
 1  Soffitta          (sopra)
 2  Dietro la casa
 3  ...
```

- Le direzioni sulla bussola (nord, sud, est, ovest e le diagonali) mettono la stanza nella casella vicina: `-` `|` `/` `\` per i collegamenti.
- Su e giù, dentro e fuori non hanno un posto sulla griglia: un segno accanto alla stanza (`^` c'è un passaggio verso l'alto, `v` verso il basso) e una nota nella legenda.
- Ogni stanza ha un numero; sotto la mappa c'è la legenda con i nomi tradotti. I nomi interi non entrano in uno schermo da telefono (circa 35 caratteri per riga).
- Solo caratteri ASCII, e sempre con un carattere monospaziato (JetBrains Mono) anche se per il testo si è scelto Literata: altrimenti le colonne non si allineano.

### Il problema di Zork

La geografia di Zork non è sempre "euclidea": andando a est e poi a ovest non sempre si torna indietro, e il labirinto è fatto apposta per confondere. Su una griglia unica due stanze possono finire nella stessa casella. Per questo la scelta 1 qui sotto.

## 3. Scelte da fare

| Domanda | Opzioni | Raccomandazione |
| --- | --- | --- |
| 1. Quanta mappa | A. dintorni: le stanze fino a 2 passi dalla stanza attuale, ridisegnate ogni volta intorno al `+`; B. tutta la mappa visitata su una griglia sola | A: sta nello schermo e non ha conflitti. Con B le stanze lontane si sovrappongono e serve scorrere in orizzontale |
| 2. Come si chiamano le stanze | Numero e legenda sotto; prime tre lettere dentro la casella (`[Cuc]`) | Numero e legenda: tre lettere si ripetono (in Zork ci sono molte "Foresta", "Labirinto", "Miniera") |
| 3. Come si apre | Solo con il comando `mappa` (anche `map`); comando più pulsante "Mappa" nel pannello + | Entrambi. Come `aiuto`, il comando lo gestisce l'app: il gioco non lo vede e non conta una mossa |
| 4. Le partite già iniziate | La mappa parte dalla stanza attuale; si prova a ricostruirla dal testo salvato | Parte dalla stanza attuale: ricostruirla dal testo sarebbe fragile |

## 4. Dove si salva

In un file `map.json` nella cartella della partita, accanto al salvataggio automatico, scritto dopo ogni comando. Contiene le stanze visitate (numero dell'oggetto) e i passaggi (da, direzione, a). Ricominciando la partita il file si cancella insieme al salvataggio automatico. Con `carica` (restore) la mappa resta com'è: è il "quaderno" del giocatore, non lo stato del gioco.

## 5. Lista di classi e risorse (proposta)

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:engine-zmachine` | `ZMachine.kt` | `currentRoom()` (numero della stanza) e `roomName(numero)` | Facile |
| 2 | `:content-pack` | `GameMap.kt` | Stanze e passaggi (`@Serializable`), `record(da, comando inglese, a)`, lettura e scrittura di `map.json` | Media |
| 3 | `:content-pack` | `MapDrawing.kt` | Dalla mappa e dalla stanza attuale al testo ASCII con legenda (griglia dei dintorni, simboli, numeri) | Media |
| 4 | `:shared-ui` | `GameScreen.kt` | Registra il passaggio dopo ogni comando; risponde a `mappa` mostrando il disegno nel testo in carattere monospaziato | Facile |
| 5 | `:shared-ui` | `quick-commands-*.json`, `ui-it.json` | Pulsante "Mappa"; testi | Facile |
| 6 | Test | `GameMapTest`, `MapDrawingTest`, prova su Zork I | Direzioni riconosciute, passaggi senza direzione, disegno di un piccolo giro, stanze sovrapposte, prova vera dalla casa alla cucina | Media |

`GameMap` e `MapDrawing` sono Kotlin puro senza interfaccia, con test: buoni esercizi se il maintainer vuole scriverne uno.

## 6. Implementazione

Scelte del maintainer: tutte le raccomandazioni della sezione 3, con la legenda delle stanze generata e `mappa` interpretato dall'app come `aiuto`.

- `GameMap` (`:content-pack`): stanze visitate e passaggi. Una direzione conta solo se il comando, già in inglese, è una direzione da sola o con `go` (`north`, `n`, `go up`, `enter`): in `put sword in case` la `in` non è un movimento.
- `MapDrawing`: la stanza attuale al centro, le altre fino a due passi. Un passaggio vale anche al contrario. Le stanze raggiunte con su, giù, dentro e fuori, o che finirebbero in una casella già occupata, non sono sulla griglia ma sono nella legenda.
- La legenda dà a ogni stanza il nome tradotto e le uscite fuori griglia (`Cucina (sopra: Soffitta, fuori: Dietro la casa)`).
- Le righe della mappa nel testo della partita iniziano con il carattere invisibile U+E003 (`MAP_LINE`): si scrivono sempre in JetBrains Mono, qualunque sia il carattere scelto.
- `map.json` sta nella cartella dei salvataggi; si cancella con il salvataggio automatico quando si ricomincia.
- Pulsante "Mappa" nel pannello +; `map` funziona in tutte le lingue.
- Test: `GameMapTest` (6), `MapDrawingTest` (6), una prova su Zork I in `ZorkOnePlayTest`; 127 in tutto il progetto.
- Provato sull'emulatore: dalla cucina, `ovest`, `est`, `esci`, `nord`, `ovest` e poi `mappa` disegna A ovest della casa con A nord della casa a est e Dietro la casa sotto, e la legenda con "dentro: Cucina".

