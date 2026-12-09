# Sessione 5: salvataggi e ripresa della partita

*Implementata il 9 dicembre 2026 su richiesta del maintainer ("renderlo giocabile e che non mi chieda ogni volta l'installazione"). Tutto il codice è dell'assistente.*

**Obiettivo della sessione**: i comandi `save` e `restore` del gioco funzionano, la partita non si perde chiudendo l'app e, riaprendola, si torna subito al punto in cui si era, senza passare dalla libreria né reimportare il gioco.

## 1. Classi e risorse

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:engine-zmachine` | `Quetzal.kt` | Scrittura e lettura dei salvataggi nel formato standard Quetzal 1.4 (IFhd, CMem compressa, Stks); legge anche UMem | Difficile |
| 2 | `:engine-zmachine` | `ZMachine.kt` | `onSave` e `onRestore` per i comandi del gioco; `autosave()` e `resume()` per il salvataggio automatico | Media |
| 3 | `:engine-zmachine` | `Opcodes.kt` | Le istruzioni `save` e `restore` usano i due collegamenti | Facile |
| 4 | `:content-pack` | `SaveStore.kt` | Salvataggi per gioco in `saves/<id>/`: `save.qzl`, `autosave.qzl`, `transcript.txt` | Facile |
| 5 | `:content-pack` | `FileStorage.kt` | Aggiunte `deleteFile`, `readSettings` e `writeSettings` (con `java.util.Properties`) | Facile |
| 6 | `:shared-ui` | `App.kt` | Riceve la cartella privata; riapre l'ultima partita in corso, ricordata in `settings.properties` | Facile |
| 7 | `:shared-ui` | `GameScreen.kt` | Riprende dal salvataggio automatico, ne scrive uno dopo ogni comando, mostra gli errori dell'interprete senza chiudere l'app, pulsante "Nuova partita" a fine gioco | Media |
| 8 | `:tools-extractor` | `Main.kt` | In console `save` e `restore` usano `<id>.qzl`; ignora il BOM che PowerShell aggiunge in una pipe | Facile |
| 9 | `:shared-ui` | `ui-it.json` | Nuovi testi `engineError` e `newGame` | Facile |

## 2. Test

| N. | Modulo | Cosa verifica |
| --- | --- | --- |
| 10 | `:engine-zmachine` | `QuetzalTest`: memoria e stack tornano uguali; salvataggio di un altro gioco o dati non validi rifiutati |
| 11 | `:content-pack` (`jvmTest`) | `SaveStoreTest`: salvataggio, salvataggio automatico, cancellazione, impostazioni |
| 12 | `:content-pack` (`jvmTest`) | `ZorkOnePlayTest`: `save`/`restore` su Zork I e ripresa da salvataggio automatico |

## 3. Scelte

- **Quetzal** per il comando `save`: è lo standard, un salvataggio si apre anche con Frotz o altri interpreti.
- **Salvataggio automatico dopo ogni comando**, nello stesso formato ma con il punto di ripartenza sull'istruzione di lettura: riprendendo, il gioco torna ad aspettare un comando. Si riapre solo dall'app, non con `restore`.
- **Un solo spazio di salvataggio per gioco**: `save` sovrascrive il precedente. Più spazi si potranno aggiungere con l'interfaccia della fase 9.
- **L'ultima partita aperta sta in `settings.properties`**: è un'impostazione, non una risorsa, quindi usa `Properties` come deciso. Tornando alla libreria con il pulsante, la volta dopo l'app parte dalla libreria.
- **I salvataggi stanno fuori dalla libreria**: rimuovere o reimportare un gioco non li cancella.

## 4. Come provarla

Sul telefono: giocare qualche mossa, chiudere l'app (anche togliendola dalle app recenti) e riaprirla: si torna nella stessa stanza con il testo di prima. In gioco `save` risponde "Ok." e `restore` riporta al punto salvato.

In console:

```
.\gradlew.bat :tools-extractor:run --args="--play ..\games\zork1\originale\Zork_I_-_The_Great_Underground_Empire_1980.zip"
```
