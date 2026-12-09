# Modalità di gioco

*Analisi, prima del codice.*

Z-Machine Rebirth offre **due modalità di gioco**, con lo stesso motore e lo stesso file di gioco:

- **Classica**: il più possibile fedele all'esperienza originale, con il minimo di aiuti.
- **Migliorata**: tutte le migliorie del progetto.

La modalità cambia solo l'interfaccia e gli aiuti, mai il gioco: stesse stanze, stessi enigmi, stesso punteggio.

## 1. Cosa c'è in ciascuna modalità

| Funzione | Classica | Migliorata |
| --- | --- | --- |
| Testo del gioco | Così come lo stampa il gioco, in un flusso unico come su un terminale | Impaginato in blocchi stile librogame |
| Riga di stato (stanza, punteggio, mosse) | Sì, come nell'originale | Sì |
| Input testuale | Sì, unico modo di giocare | Sì, facoltativo |
| Pad a frecce | No | Sì |
| Barra dei verbi con icone | No | Sì |
| Inventario con icone | No (si usa il comando `inventory`) | Sì |
| Automap | No | Sì, con note per stanza |
| Undo di più mosse | No (Zork v3 non lo prevedeva) | Sì |
| Salvataggi | Solo con i comandi del gioco (`save`, `restore`) | Slot con anteprima e metadati |
| Illustrazioni | No | Sì, facoltative |
| Musica ed effetti sonori | No | Sì, facoltativi |
| Storico dei paragrafi | Scorrimento del testo | Storico consultabile |
| Traduzione | Da decidere (sezione 3) | Sì |

Anche in modalità classica restano gli aspetti pratici necessari su un telefono: tastiera del sistema, dimensione del carattere, tema chiaro o scuro, salvataggio automatico quando l'app va in pausa.

## 2. Effetti sull'architettura

- **Motore e pacchetti invariati**: `:engine-zmachine` e `:content-pack` non sanno nulla delle modalità.
- **Solo `:shared-ui` cambia**: la modalità decide quali parti dell'interfaccia mostrare.
- **La modalità è legata alla partita**: si salva insieme al salvataggio, così riprendendo una partita si ritrova la stessa modalità.
- **Undo e automap** raccolgono dati solo in modalità migliorata: in classica non c'è niente da calcolare in più.

## 3. Domande aperte

| Domanda | Opzioni | Raccomandazione |
| --- | --- | --- |
| Come si implementano le due modalità | Una sola app con la scelta della modalità a inizio partita; una sola app con un interruttore nelle impostazioni; due app separate (product flavor) | Una sola app, scelta a inizio partita: un solo APK, un solo codice, nessuna configurazione Gradle in più |
| Si può cambiare modalità durante una partita | Mai; solo da classica a migliorata; sempre | Sempre, dalle impostazioni della partita |
| La traduzione è disponibile in classica | Sì, è accessibilità e non un aiuto; no, solo testo originale | Sì: la lingua è una scelta a parte, non un aiuto al gioco |
| Classica con l'aspetto di un terminale d'epoca | Sì (caratteri monospaziati, colori fissi); no, aspetto neutro | Sì, con caratteri e colori semplici e liberi |
