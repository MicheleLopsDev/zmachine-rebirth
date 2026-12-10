# Documentazione di Z-Machine Rebirth

Per sapere a che punto siamo: **[Stato del progetto](00-stato.md)**.

Ogni aspetto del progetto ha il suo documento. Leggere nell'ordine:

1. [Decisioni](01-decisioni.md): scelte prese e scelte aperte.
2. [Architettura](02-architettura.md): moduli, controlli, salvataggi, Android Studio, piano a fasi.
3. [Traduzione multilingua](03-traduzione-multilingua.md): come si traduce un gioco senza modificarlo.
4. [Tool di estrazione](04-tool-di-estrazione.md): come si analizza un file `.z3`.
5. [Licenze e marchi](05-licenze-e-marchi.md): cosa è libero, cosa no, e le regole che ne derivano.
6. [Stile del codice](06-stile-del-codice.md): codice da esempio per chi inizia con Kotlin, pochi commenti, solo dove servono.
7. [Distribuzione](07-distribuzione.md): Play Store, itch.io, costi, requisiti, GPLv3 negli store.
8. [Modalità di gioco](08-modalita-di-gioco.md): classica e migliorata, cosa c'è in ciascuna.
9. [Giochi supportati](09-giochi-supportati.md): versioni supportate, impronte SHA-256, verifica ed estrazione.
10. [Analisi dell'archivio di Zork I](10-analisi-archivio-zork1.md): cosa contiene lo zip, cosa si usa, cosa si scarta, cosa serve per leggerlo.
11. [Avvio e importazione dei giochi](11-avvio-e-importazione.md): controllo SHA-256 automatico e bloccante all'importazione, su Android e Windows.
12. [Sessione 1: importazione di un gioco](12-sessione-1-importazione.md): classi, test e risorse della prima sessione di sviluppo.
13. [Formato delle risorse](13-formato-delle-risorse.md): tutte le risorse in file JSON separati, uno per tipo di contenuto.
14. [Sessione 2: installazione e libreria](14-sessione-2-libreria.md): classi, test e risorse della seconda sessione di sviluppo.
15. [Sessione 3: interprete in console](15-sessione-3-interprete.md): l'interprete Z-Machine v3 che fa giocare Zork I sul PC.
16. [Sessione 4: Zork I su Android](16-sessione-4-android.md): importazione dal telefono e schermata di gioco.
17. [Sessione 5: salvataggi](17-sessione-5-salvataggi.md): Quetzal, salvataggio automatico e ripresa della partita.
18. [Sessione 6: estrazione dei testi](18-estrazione-testi.md): il comando `--strings`, il formato di `strings_<lingua>.json` e come aggiungere una lingua.
19. [Sessione 7: foglio di traduzione](19-foglio-di-traduzione.md): CSV per Google Fogli con contesto, bozza automatica e rilettura in `strings_<lingua>.json`.
20. [Sessione 8: il gioco tradotto](20-gioco-tradotto.md): testi per indirizzo nell'interprete, articoli accordati al genere, comandi in italiano, importazione della traduzione nell'app.
21. [Versioni di prova](21-release.md): APK di prova su GitHub, installazione, cosa serve per giocare, elenco delle versioni.
22. [Tema e caratteri](22-tema-e-caratteri.md): tema chiaro, scuro o di sistema; carattere, dimensione, grassetto, interlinea e colore del testo; caratteri OFL.
23. [Migliorie per il giocatore](23-migliorie-per-il-giocatore.md): piccole comodità per giocare sul telefono, con pro e contro, da scegliere.
24. [Comandi rapidi](24-comandi-rapidi.md): pulsante + nella barra di scrittura con direzioni (frecce e lettere) e comandi più comuni, che scrivono nel prompt.
25. [Oggetti evidenziati e ipertesto](25-oggetti-evidenziati.md): nomi degli oggetti colorati, in corsivo e toccabili, riconosciuti dall'interprete.
26. [Comando mappa](26-mappa.md): mappa ASCII delle stanze visitate con il + sulla stanza attuale.
27. [Zork II e Zork III](27-zork2-e-zork3.md): archivi supportati, cosa serve per tradurli, riuso della traduzione di Zork I.
28. [Icona dell'app](28-icona.md): la lanterna con la Z, icona adattiva e per Android 6 e 7.
29. [Traduzioni dentro l'app](29-traduzioni-nell-app.md): la traduzione italiana di Zork I, II e III nelle risorse, con la nota MIT (superato dal doc 30).
30. [Pacchetti di traduzione](30-pacchetti-traduzione.md): le traduzioni in zip separati, scaricabili e rimovibili, come le patch amatoriali.
31. [Libreria e lingue](31-libreria-e-lingue.md): i segnaposto dei giochi supportati e la scelta della lingua per ogni gioco.
32. [Accordo e scelta degli oggetti](32-accordo-e-scelta-oggetti.md): le desinenze tra graffe per accordare gli aggettivi e la riga degli oggetti per i comandi con i puntini.
33. [Suono dei comandi](33-suono-dei-comandi.md): il campanellino quando si preme un comando, da dove viene, quando suona e come si spegne.
34. [Scrittura animata](34-scrittura-animata.md): il testo che compare a poco a poco con le stelline mentre scrive.
35. [Accordo con l'oggetto del comando](35-accordo-oggetto-del-comando.md): "È già aperta", "Presa", nomi colorati e lingua senza perdere la traduzione.
36. [Versione per PC](36-versione-pc.md): il modulo `desktop` con Compose Desktop e lo zip portabile per itch.io.
37. [Pagina su itch.io](37-pagina-itch.md): testi, campi e immagini pronti da incollare.
38. [Regole generali e metodo delle traduzioni](38-regole-generali-e-traduzioni.md): il documento finale, con le regole da riusare in altri progetti e il modo di creare e distribuire le traduzioni.

## Flusso di lavoro

- I commit vengono preparati dall'assistente; le push le fa il maintainer.
- Prima i documenti di analisi, poi il codice.
- Un documento separato per ogni aspetto del progetto.
- [Stato del progetto](00-stato.md) aggiornato a ogni passo: fatto, in corso, prossimi passi, decisioni aperte.
- Prima di ogni sessione di sviluppo l'assistente presenta la lista di classi e risorse da implementare. Il maintainer sceglie quelle che vuole scrivere: per quelle riceve una traccia (cosa fa, ingressi e uscite, casi limite, casi di test) e poi una revisione. Il resto lo implementa l'assistente.
