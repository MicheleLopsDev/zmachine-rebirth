# Scrittura animata della risposta

**Stato:** analisi, in attesa delle scelte del maintainer (10 dicembre 2026).

Richiesta del maintainer: mentre il gioco scrive il testo, un'icona animata con dei puntini che "si duplicano e fanno cose", come quella di Claude Code. L'animazione sarà nostra, a tema magia, non una copia di quella.

## Il problema

La risposta del gioco arriva tutta insieme, in pochi millisecondi. Un'animazione "mentre scrive" non si vedrebbe, quindi serve un momento in cui il testo si sta scrivendo.

## Proposta: il testo compare a poco a poco

1. **Il testo esce un pezzo alla volta**, come scritto da una penna magica. La velocità si adatta alla lunghezza, così ogni risposta finisce in al massimo un secondo circa: le risposte brevi escono quasi subito, le descrizioni lunghe in un secondo.
2. **Mentre scrive**, in fondo al testo, al posto del prompt ">", ci sono tre stelline (✦) che si accendono, crescono e si spengono una dopo l'altra. Ogni tanto una si sdoppia in una scintilla più piccola che sale e svanisce.
3. **Un tocco sul testo** lo fa comparire tutto subito, per chi legge veloce.
4. **Il secondo campanellino** suona quando il testo ha finito di comparire, non dopo un quarto di secondo fisso. Così corrisponde davvero a "quando finisce di scrivere".
5. Nelle Impostazioni, **Testo animato** sì/no, acceso all'inizio. Con il no il testo compare subito come oggi, e le stelline non ci sono.

Il salvataggio automatico, la mappa e la riga di stato si aggiornano subito come oggi: l'animazione cambia solo quanto testo si vede.

## Alternativa

Solo le stelline per mezzo secondo, poi tutto il testo insieme. È più semplice, ma è un'attesa finta e rallenta il gioco senza dare niente in cambio.

## Come funziona nel codice

- `GameScreen`: `shownLength`, quanti caratteri della trascrizione si vedono. Un `LaunchedEffect` lo fa crescere fino alla fine a ogni nuova risposta.
- `MagicDots`: un piccolo composable con tre stelline animate (`rememberInfiniteTransition`), colorate come il testo degli oggetti.
- I marcatori degli oggetti non si spezzano: se il taglio cade dentro un oggetto, l'oggetto compare intero.
