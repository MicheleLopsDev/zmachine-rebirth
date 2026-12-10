# Libreria con i segnaposto e lingua per gioco

**Stato:** fatto il 10 dicembre 2026, provato sul Razr.

Richiesta del maintainer: all'avvio la libreria mostra già tutti i giochi supportati. Toccando un gioco non installato, l'app chiede dove sta il suo zip e lo installa. Per ogni gioco si sceglie la lingua tra i pacchetti pubblicati su GitHub ([Pacchetti di traduzione](30-pacchetti-traduzione.md)).

## 1. Come si comporta

| Stato del gioco | Cosa si vede | Toccandolo |
| --- | --- | --- |
| Non installato | Segnaposto con bordo normale e "Non installato: tocca e scegli lo zip del gioco" | Si apre la scelta del file; lo zip passa i soliti controlli (SHA-256, header) e il gioco si installa |
| File della storia sparito | "Il file del gioco manca: tocca per importare di nuovo lo zip" | Come sopra; la lingua scelta e i salvataggi restano |
| Pronto | Bordo del colore dei comandi e, sotto, **Lingua: …** | Si gioca |

**Lingua: …** apre le scelte del gioco: **Inglese (originale)** e una voce per ogni pacchetto dell'indice che vale per la versione installata. Scegliere un pacchetto lo scarica, ne controlla l'impronta e lo installa; scegliere l'inglese toglie la traduzione. Se l'indice non si scarica (niente rete), resta solo l'inglese, con un avviso.

Accanto a **Lingua** c'è **Togli il gioco**: dopo una conferma il gioco torna segnaposto. Si sceglie se tenere i salvataggi (tornano utili reimportando il gioco) o cancellare anche salvataggi e mappa. La traduzione del gioco va via con lui.

Il pulsante **Importa un gioco** non c'è più: lo sostituiscono i segnaposto. **Importa una traduzione** resta, per uno zip o un json fatto a mano.

## 2. Scelte fatte

| Scelta | Decisione | Perché |
| --- | --- | --- |
| Dove si ricorda la lingua | In `game.json` del gioco, campo `language` (assente = inglese) | Sta con il gioco; reimportando lo zip resta; un `game.json` vecchio senza campo vale come inglese |
| Quante lingue per gioco | Una: una nuova traduzione prende il posto della precedente | Semplice da capire e da mostrare |
| Zip di un altro gioco scelto da un segnaposto | Si installa lo stesso, se è un gioco supportato valido, e il messaggio dice quale | Non c'è niente di sbagliato da impedire |
| Togliere un gioco | Due conferme a scelta: "Sì, tieni i salvataggi" oppure "Sì, cancella anche salvataggi e mappa" | Il maintainer ha segnalato che mancava; così non si perde una partita per sbaglio |
| Quando si legge l'indice | Una volta, all'apertura della libreria, in background | Le scelte della lingua sono pronte senza attese |

## 3. Codice

| Cosa | Dove |
| --- | --- |
| `InstalledGame.language`, `readChosenTranslation`, `removeTranslation(id)` | `content-pack` (`InstalledGame.kt`, `GameLibrary.kt`) |
| Segnaposto (`GameCard`) e scelta della lingua (`LanguageChoice`) | `shared-ui/.../LibraryScreen.kt` |
| L'app apre il gioco con la lingua scelta | `App.kt` |
| Togliere un gioco: `GameLibrary.remove`, `SaveStore.deleteGame`, `ConfirmRemoveGame` | `content-pack`, `LibraryScreen.kt` |
| Test | `TranslationPackageTest`: lingua scelta, rimozione, reimportazione, cambio di lingua; `SaveStoreTest`: cancellare un gioco lascia gli altri |
