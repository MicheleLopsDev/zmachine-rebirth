# Stato del progetto

**Ultimo aggiornamento:** 10 dicembre 2026
**Fase attuale:** progetto concluso il 10 dicembre 2026 (ultima versione 0.1.4-test, Android e Windows)

Questo documento dice a che punto è il progetto. Si aggiorna a ogni passo, così è facile riprendere il lavoro o tornare indietro. I dettagli di ogni aspetto stanno nei documenti dedicati, elencati nell'[indice](README.md).

## In breve

**Il progetto è concluso.** Il maintainer lo ha chiuso il 10 dicembre 2026 dopo la versione per PC. Le regole da riusare e il metodo delle traduzioni sono raccolti in [Regole generali e metodo delle traduzioni](38-regole-generali-e-traduzioni.md). Le voci "In corso" e "Prossimi passi" qui sotto restano come promemoria, se un giorno si riprende.

La sessione 1 (importazione con SHA-256) e la sessione 2 (installazione e libreria) sono completate. Con la sessione 3 l'interprete Z-Machine v3 fa giocare Zork I in console (`tools-extractor --play`) e con la sessione 4 lo stesso codice gira nell'app Android: si importa lo zip dal telefono e si gioca in inglese. Con la sessione 5 funzionano `save` e `restore` (Quetzal), la partita si salva da sola dopo ogni comando e l'app riapre l'ultima partita. Con la sessione 6 il comando `tools-extractor --strings` estrae tutti i testi in `strings_en.json`, da cui chiunque può creare una traduzione. Con la sessione 7 `--export-csv` e `--import-csv` portano i testi in un foglio (Google Fogli, con GOOGLETRANSLATE per la bozza) e ritorno. Con la sessione 8 l'interprete usa strings_<lingua>.json: testi tradotti per indirizzo, articoli accordati al genere degli oggetti e comandi in italiano; la traduzione si importa nell'app. Mancano mappa e grammatica, accordo degli aggettivi e modelli di frase.

## Fatto

| Data | Cosa | Documento |
| --- | --- | --- |
| 2026-12-09 | Revisione critica della pre analisi v2.1 | [Architettura](02-architettura.md) |
| 2026-12-09 | Verifica di licenze e marchi di Zork | [Licenze e marchi](05-licenze-e-marchi.md) |
| 2026-12-09 | Scelta del metodo di traduzione (per indirizzo con modelli di frase) | [Traduzione multilingua](03-traduzione-multilingua.md) |
| 2026-12-09 | Analisi dei tool di estrazione | [Tool di estrazione](04-tool-di-estrazione.md) |
| 2026-12-09 | Architettura v2.2 con KMP, Android Studio, semplicità e compatibilità | [Architettura](02-architettura.md) |
| 2026-12-09 | Regole sullo stile del codice e dei commenti | [Stile del codice](06-stile-del-codice.md) |
| 2026-12-09 | README per GitHub e cartella `docs/` | [README](../README.md) |
| 2026-12-09 | Regola: lista di classi e risorse prima di ogni sessione di sviluppo | [Decisioni](01-decisioni.md) |
| 2026-12-09 | Repository git locale e primo commit (documentazione, LICENSE GPLv3) | [README](../README.md) |
| 2026-12-09 | Scheletro del progetto per Android Studio (Gradle KTS, version catalog, 5 moduli) | [Architettura](02-architettura.md) |
| 2026-12-09 | Distribuzione gratuita (Play Store, itch.io) e regole di licenza degli asset | [Distribuzione](07-distribuzione.md), [Licenze e marchi](05-licenze-e-marchi.md) |
| 2026-12-09 | Aggiunta la fase 7, analisi delle risorse a budget zero, prima del codice del gioco | [Architettura](02-architettura.md) |
| 2026-12-09 | Fase 0 verificata: build, test e APK di debug funzionanti; repository pubblicato su GitHub | [README](../README.md) |
| 2026-12-09 | Analisi delle due modalità di gioco (classica e migliorata): una sola app, scelta a inizio partita | [Modalità di gioco](08-modalita-di-gioco.md) |
| 2026-12-09 | Sezione del README su dove trovare i giochi originali | [README](../README.md#dove-trovare-i-giochi-originali) |
| 2026-12-09 | Cartella locale `games/` per i file di gioco scaricati, esclusa da git | [Tool di estrazione](04-tool-di-estrazione.md) |
| 2026-12-09 | Zork I: versione supportata fissata (release 88, serial 840726) con impronte SHA-256 | [Giochi supportati](09-giochi-supportati.md) |
| 2026-12-09 | Analisi dell'archivio di Zork I: si usa solo il file della storia, il resto si scarta; lettura zip e SHA-256 con `expect`/`actual` | [Analisi dell'archivio di Zork I](10-analisi-archivio-zork1.md) |
| 2026-12-09 | Verifica ed estrazione dei file di gioco in codice comune; scelta del file per piattaforma (Android interna/SD, Windows) | [Architettura](02-architettura.md), [Analisi dell'archivio di Zork I](10-analisi-archivio-zork1.md) |
| 2026-12-09 | Avvio e importazione: controllo SHA-256 automatico e bloccante solo all'importazione, copia privata del gioco | [Avvio e importazione dei giochi](11-avvio-e-importazione.md) |
| 2026-12-09 | Lista di classi e risorse della sessione 1 (importazione) | [Sessione 1](12-sessione-1-importazione.md) |
| 2026-12-09 | Sessione 1 implementata: header, checksum, SHA-256, lettura zip, importazione bloccante, estrattore; 20 test | [Sessione 1](12-sessione-1-importazione.md) |
| 2026-12-09 | Regola: tutte le risorse in file JSON separati; giochi supportati spostati in `supported-games.json` (kotlinx.serialization); accenti corretti nell'output dell'estrattore; 22 test | [Formato delle risorse](13-formato-delle-risorse.md) |
| 2026-12-09 | Regola: componenti standard di Kotlin, poi framework collaudati, codice a mano solo per prestazioni | [Stile del codice](06-stile-del-codice.md) |
| 2026-12-09 | Sessione 1 verificata sul PC (22 test, APK) e pubblicata su GitHub | [Sessione 1](12-sessione-1-importazione.md) |
| 2026-12-09 | Lista di classi e risorse della sessione 2 (installazione e libreria) | [Sessione 2](14-sessione-2-libreria.md) |
| 2026-12-09 | Sessione 2 implementata: FileStorage, GameLibrary, game.json, opzioni --install e --list dell'estrattore; 34 test | [Sessione 2](14-sessione-2-libreria.md) |
| 2026-12-09 | Sessione 3: interprete Z-Machine v3 (testo, oggetti, dizionario, istruzioni) e opzione --play; Zork I si gioca in console; 41 test | [Sessione 3](15-sessione-3-interprete.md) |
| 2026-12-09 | Sessione 4: app Android con importazione dal telefono, libreria e schermata di gioco | [Sessione 4](16-sessione-4-android.md) |
| 2026-12-09 | Sessioni 3 e 4 verificate sul PC, app installata sul telefono del maintainer, pubblicate su GitHub | [Sessione 4](16-sessione-4-android.md) |
| 2026-12-09 | Sessione 5: salvataggi Quetzal, salvataggio automatico, ripresa dell'ultima partita; 50 test | [Sessione 5](17-sessione-5-salvataggi.md) |
| 2026-12-09 | Sessione 5 verificata sul PC, installata sul telefono e pubblicata su GitHub | [Sessione 5](17-sessione-5-salvataggi.md) |
| 2026-12-09 | Sessione 6: disassemblatore v3, estrazione dei testi (`--strings`, 1.743 testi di Zork I), guida per aggiungere una lingua; 58 test | [Estrazione dei testi](18-estrazione-testi.md) |
| 2026-12-09 | Decisione: prima bozza con Google Fogli e GOOGLETRANSLATE, poi revisione dell'assistente con il contesto | [Foglio di traduzione](19-foglio-di-traduzione.md) |
| 2026-12-09 | Sessione 7: contesto di ogni testo, comandi `--export-csv` e `--import-csv` (Apache Commons CSV); 62 test | [Foglio di traduzione](19-foglio-di-traduzione.md) |
| 2026-12-09 | Sessione 8: traduzione nell'interprete, articoli secondo il genere, comandi in italiano (input_it.json), importazione della traduzione nell'app; 78 test | [Il gioco tradotto](20-gioco-tradotto.md) |
| 2026-12-09 | Guida "aiuto" nel gioco: comandi, direzioni e consigli da help_it.json, mostrata dall'app senza passare al gioco; 80 test | [Il gioco tradotto](20-gioco-tradotto.md#6-la-guida-aiuto) |
| 2026-12-09 | Prima versione di prova 0.1.0-test pubblicata su GitHub come pre-release (APK di debug) | [Versioni di prova](21-release.md) |
| 2026-12-09 | Guida anche in inglese (help_en.json): "help" senza traduzione, "aiuto" o "help" in italiano; 81 test | [Il gioco tradotto](20-gioco-tradotto.md#6-la-guida-aiuto) |
| 2026-12-09 | Versione di prova 0.1.1-test pubblicata su GitHub (guida anche in inglese) | [Versioni di prova](21-release.md) |
| 2026-12-10 | Zork I in italiano verificato sul telefono del maintainer | [Il gioco tradotto](20-gioco-tradotto.md) |
| 2026-12-10 | Analisi di tema (chiaro, scuro, sistema) e caratteri (OFL, licenze verificate), con lista di classi e risorse | [Tema e caratteri](22-tema-e-caratteri.md) |
| 2026-12-10 | Elenco di migliorie per il giocatore con pro e contro | [Migliorie per il giocatore](23-migliorie-per-il-giocatore.md) |
| 2026-12-10 | Tema e caratteri implementati: schermata Impostazioni con anteprima, cinque caratteri OFL, tavolozze controllate dal test del contrasto WCAG | [Tema e caratteri](22-tema-e-caratteri.md#8-implementazione) |
| 2026-12-10 | Analisi dei comandi rapidi: pulsante + con direzioni a frecce e comandi comuni | [Comandi rapidi](24-comandi-rapidi.md) |
| 2026-12-10 | Migliorie 1-6: tastiera senza correzione, comandi evidenziati, schermo acceso, comandi precedenti, testo selezionabile, schermata Informazioni; 100 test | [Migliorie per il giocatore](23-migliorie-per-il-giocatore.md#fatte) |
| 2026-12-10 | Comandi rapidi (pulsante + con rosa dei venti e comandi comuni), cornice dei giochi nella libreria, titolo in IBM Plex Mono grassetto; 105 test | [Comandi rapidi](24-comandi-rapidi.md#5-implementazione) |
| 2026-12-10 | Oggetti evidenziati (colore e corsivo vero) e toccabili: l'interprete marca i nomi da print_obj e le parole degli oggetti presenti; 114 test | [Oggetti evidenziati](25-oggetti-evidenziati.md) |
| 2026-12-10 | Analisi del comando mappa (ASCII, stanze visitate, + sulla stanza attuale) | [Comando mappa](26-mappa.md) |
| 2026-12-10 | Comando mappa: stanze visitate in ASCII intorno al +, legenda con i nomi, pulsante nel pannello +; 127 test | [Comando mappa](26-mappa.md#6-implementazione) |
| 2026-12-10 | Zork II (release 48) e Zork III (release 17) supportati: impronte SHA-256 in `supported-games.json`, importazione dagli zip verificata, testi estratti (1.758 e 1.469) e fogli CSV per Google Fogli | [Zork II e Zork III](27-zork2-e-zork3.md), [Giochi supportati](09-giochi-supportati.md) |
| 2026-12-10 | Nuova icona dell'app (lanterna con la Z del maintainer), adattiva da Android 8 | [Icona dell'app](28-icona.md) |
| 2026-12-10 | Zork II e III: bozza del maintainer rivista con il contesto, `strings_it.json` per i due giochi; l'estrattore ora trova anche i testi subito dopo il codice (4 in Zork II, 34 in Zork III) | [Zork II e Zork III](27-zork2-e-zork3.md#7-revisione-e-testi-recuperati) |
| 2026-12-10 | Zork II e III: `objects_it.json`, `input_it.json` (con gli incantesimi in F) e guida; accenti dei fogli rivisti corretti; provati in console | [Zork II e Zork III](27-zork2-e-zork3.md#8-oggetti-comandi-e-guida) |
| 2026-12-10 | Traduzione italiana di Zork I, II e III dentro l'app, nota MIT in Informazioni; versione 0.1.2-test installata sul Razr | [Traduzioni dentro l'app](29-traduzioni-nell-app.md) |
| 2026-12-10 | Traduzioni tolte dall'app e trasformate in pacchetti zip separati: importazione dello zip, **Traduzioni disponibili** con download e controllo SHA-256, **Togli la traduzione**, `--pack` e `--index` nell'estrattore | [Pacchetti di traduzione](30-pacchetti-traduzione.md) |
| 2026-12-10 | Libreria con i segnaposto dei tre giochi (tocco = importa lo zip) e **Lingua** per ogni gioco dai pacchetti su GitHub; **Togli il gioco** con conferma (tenendo o cancellando i salvataggi); download provato sul Razr con Zork II | [Libreria e lingue](31-libreria-e-lingue.md) |
| 2026-12-10 | Impostazioni: "Cancella giochi e salvataggi", con conferma, per ripartire da zero (restano le impostazioni di lettura) | [Release](21-release.md) |
| 2026-12-10 | Migliorie chiuse: la versione attuale è quella definitiva, escluse annulla, trascrizione leggera e più salvataggi; la versione PC resta da fare | [Migliorie](23-migliorie-per-il-giocatore.md) |
| 2026-12-10 | Versione per PC: modulo `desktop` (Compose Desktop), zip portabile con Java incluso (`:desktop:packageZip`), Invio e frecce per i comandi, testi senza "tocca" | [Versione per PC](36-versione-pc.md) |
| 2026-12-10 | Release 0.1.4-test (APK e zip Windows) e pagina itch.io preparata | [Versione per PC](36-versione-pc.md), [Pagina su itch.io](37-pagina-itch.md) |
| 2026-12-10 | Documento finale e chiusura del progetto | [Regole generali e metodo delle traduzioni](38-regole-generali-e-traduzioni.md) |

## In corso

| Cosa | Chi | Note |
| --- | --- | --- |
| Revisione della documentazione | Maintainer | Lettura e commenti sui documenti in `docs/` |
| Prova sul telefono e revisione delle sessioni 1-5 | Maintainer | Vedi [Sessione 5](17-sessione-5-salvataggi.md#4-come-provarla) |
| Prova di tema, caratteri e migliorie sul telefono | Maintainer | Installata sul Razr il 10 dicembre; vedi [Tema e caratteri](22-tema-e-caratteri.md#come-provarla) |
| Prova dei comandi rapidi, degli oggetti evidenziati e della mappa sul telefono | Maintainer | Vedi [Comandi rapidi](24-comandi-rapidi.md) e [Oggetti evidenziati](25-oggetti-evidenziati.md) |

## Prossimi passi

1. Release 0.1.2-test e 0.1.3-test pubblicate il 10 dicembre 2026.
2. Versione per PC: fatta (vedi [Versione per PC](36-versione-pc.md)). Zip pubblicato nella release 0.1.4-test su GitHub. Pagina itch.io pronta da incollare (vedi [Pagina su itch.io](37-pagina-itch.md)): la crea il maintainer con il suo account.
3. Accordi rimasti, nomi colorati e lingua: fatti, vedi [Accordo con l'oggetto del comando](35-accordo-oggetto-del-comando.md). Pacchetti v3 e release 0.1.3-test pubblicati.
4. Accordo degli aggettivi ("è chiuso/chiusa") e scelta rapida degli oggetti: fatti, vedi [Accordo e scelta degli oggetti](32-accordo-e-scelta-oggetti.md). Pacchetti di traduzione v2 pubblicati; "Preso/Presa" fatto con il doc 35.
5. Suoni "campanellino" per il comando e per la risposta: fatti, vedi [Suono dei comandi](33-suono-dei-comandi.md).
6. Testo che compare a poco a poco con le stelline animate: fatto, vedi [Scrittura animata](34-scrittura-animata.md).
7. Lingua: si torna all'inglese senza perdere la traduzione (doc 35).
8. Chiudere le scelte aperte del tool di estrazione (vedi [Decisioni](01-decisioni.md)).
9. Estrattore completo: mappa e grammatica.

Le migliorie per il giocatore si fermano a quelle fatte: annulla, trascrizione più leggera e più spazi di salvataggio sono escluse (vedi [Migliorie](23-migliorie-per-il-giocatore.md#escluse)).

## Decisioni aperte

L'elenco completo con opzioni e raccomandazioni è in [Decisioni](01-decisioni.md#aperte). Le più urgenti:

- dove gira l'estrattore (desktop o anche nell'app);
- lingua del README (italiano, inglese o entrambi);
- se pagare l'account Play Store (25 dollari una tantum) o pubblicare solo su F-Droid, GitHub e itch.io.

## Fasi

| Fase | Contenuto | Stato |
| --- | --- | --- |
| 0 | Struttura del progetto | Completata |
| 1 | Header e memoria | Fatta |
| 2 | Abbreviazioni e Z-string | Fatta (sessione 3) |
| 3 | Albero oggetti e dizionario | Fatta (sessione 3) |
| 4 | Disassemblatore e stringhe in linea | Fatta (sessione 6) |
| 5 | Mappa delle uscite e grammatica | Da iniziare |
| 6 | Esportazione e strumento desktop | In corso (`strings_en.json` fatto) |
| 7 | Analisi delle risorse (nessun codice) | Da iniziare |
| 8 | Esecuzione istruzioni, turno, undo, salvataggi | Fatta (istruzioni e salvataggi; undo escluso) |
| 9 | Interfaccia | In corso (tema, caratteri, Impostazioni e Informazioni fatti) |
| 10 | Traduzione multilingua | Da iniziare |
| 11 | Illustrazioni e audio | Da iniziare |
| 12 | Pubblicazione (Play Store, itch.io) | Da iniziare |
