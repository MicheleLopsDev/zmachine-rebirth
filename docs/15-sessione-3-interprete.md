# Sessione 3: interprete Z-Machine v3 in console

*Implementata il 9 dicembre 2026 su richiesta del maintainer ("prosegui fino ad avere del software che gira"). Tutto il codice è dell'assistente.*

**Obiettivo della sessione**: eseguire Zork I dall'inizio alla fine in una console del PC, con lo stesso codice comune che userà l'app Android. L'interprete legge il testo, gestisce l'albero degli oggetti, divide i comandi in parole e li cerca nel dizionario, ed esegue tutte le istruzioni della versione 3.

Questa sessione anticipa le fasi 2, 3 e 8 dell'[Architettura](02-architettura.md): l'estrattore completo (disassemblatore, mappa, grammatica) resta da fare.

## 1. Classi e funzioni

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:engine-zmachine` | `ZText.kt` | Decodifica del testo (alfabeti, abbreviazioni, caratteri ZSCII) e codifica delle parole del dizionario | Media |
| 2 | `:engine-zmachine` | `ObjectTable.kt` | Albero degli oggetti: attributi, genitore, fratello, figlio, proprietà, nome | Media |
| 3 | `:engine-zmachine` | `Dictionary.kt` | Divisione della riga in parole, ricerca nel dizionario, buffer di analisi | Media |
| 4 | `:engine-zmachine` | `ZMachine.kt` | Stato della macchina (memoria, stack, chiamate), lettura delle istruzioni, salti, `run()` e `provideInput()`, riga di stato | Difficile |
| 5 | `:engine-zmachine` | `Opcodes.kt` | Esecuzione delle istruzioni 2OP, 1OP, 0OP e VAR della versione 3 | Difficile |
| 6 | `:engine-zmachine` | `StoryHeader.kt` | Aggiunte `writeByte` e `writeWord` | Facile |
| 7 | `:tools-extractor` | `Main.kt` | Nuova opzione `--play <zip o storia>`: verifica il gioco e lo fa giocare in console | Facile |

## 2. Test

| N. | Modulo | Cosa verifica |
| --- | --- | --- |
| 8 | `:engine-zmachine` | `ZTextTest`: codifica e decodifica di parole e punteggiatura |
| 9 | `:engine-zmachine` | `ZMachineTest`: piccoli programmi scritti a mano (stampa, somma, numeri negativi) |
| 10 | `:content-pack` (`jvmTest`) | `ZorkOnePlayTest`: le prime mosse di Zork I sul file reale, saltato senza `zmr.zork1.zip` |

## 3. Scelte

- **Niente thread**: `run()` esegue istruzioni finché il gioco chiede una riga (`WAITING_FOR_INPUT`) o finisce (`FINISHED`); la riga si passa con `provideInput()`. La stessa classe funziona in console e nell'interfaccia Compose senza coroutine.
- **Le istruzioni stanno in `Opcodes.kt`** come funzioni di estensione di `ZMachine`, per non avere un solo file troppo lungo.
- **Salvataggio e caricamento non ci sono ancora**: il gioco risponde "Failed." La prossima sessione può aggiungere il formato Quetzal (vedi [Decisioni](01-decisioni.md#aperte)).
- **Finestre, suoni e flussi di output si ignorano**: Zork I non li usa.
- **Il gioco scrive in maiuscolo e minuscolo, ma il giocatore può scrivere come vuole**: la riga viene convertita in minuscolo prima dell'analisi.

## 4. Come provarla

```
.\gradlew.bat :tools-extractor:run --args="--play ..\games\zork1\originale\Zork_I_-_The_Great_Underground_Empire_1980.zip"
```

Dal terminale di Android Studio si gioca scrivendo i comandi in inglese (`open mailbox`, `north`, `take lamp`). Per uscire: `quit` e poi `y`.

## 5. Finita quando

- `.\gradlew.bat :engine-zmachine:jvmTest :content-pack:jvmTest` passa.
- Con `--play` si arriva almeno fino alla cantina sotto la botola (casa, tappeto, lampada) senza errori dell'interprete.
