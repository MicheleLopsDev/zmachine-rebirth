# Migliorie per il giocatore

*Scritta il 10 dicembre 2026, rivista lo stesso giorno: il maintainer ha deciso che le migliorie si fermano a quelle già fatte.*

Le migliorie fanno parte della versione attuale e non cambiano il gioco (stanze, enigmi, punteggio). Il tema e i caratteri sono in [Tema e caratteri](22-tema-e-caratteri.md).

## Fatte

| Miglioria | Come |
| --- | --- |
| Tastiera senza correzione automatica | `KeyboardOptions(capitalization = None, autoCorrectEnabled = false)` |
| Comandi evidenziati | Righe `>` in grassetto nel colore `command` del tema, controllato dal test del contrasto |
| Schermo sempre acceso durante la partita | `Modifier.keepScreenOn()` solo nella schermata di partita |
| Comandi precedenti | Pulsante "↑" tra il campo e "Invia"; i comandi si ricavano anche dal testo salvato |
| Testo selezionabile | `SelectionContainer` intorno al testo della partita |
| Schermata Informazioni | Versione, GPLv3, codice sorgente, avviso sui marchi, crediti e testo OFL dei caratteri |
| Comandi rapidi | Pannello "+" con rosa dei venti e comandi comuni: [Comandi rapidi](24-comandi-rapidi.md) |
| Oggetti evidenziati e toccabili | [Oggetti evidenziati](25-oggetti-evidenziati.md) |
| Comando mappa | [Comando mappa](26-mappa.md) |

Classi: `GameScreen.kt`, `TranscriptText.kt`, `CommandHistory.kt`, `AboutScreen.kt` con `about-it.json`, con i test `TranscriptTextTest` e `CommandHistoryTest`.

## Escluse

Non si fanno: la versione attuale è quella definitiva.

- Annulla l'ultima mossa (e con lei la [modalità migliorata](08-modalita-di-gioco.md)).
- Trascrizione più leggera: il salvataggio tiene già solo gli ultimi 20.000 caratteri.
- Più spazi di salvataggio: resta uno spazio per gioco più il salvataggio automatico.
