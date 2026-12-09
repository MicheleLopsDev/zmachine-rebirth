# Stato del progetto

**Ultimo aggiornamento:** 9 dicembre 2026
**Fase attuale:** sessione 2 implementata (installazione e libreria)

Questo documento dice a che punto è il progetto. Si aggiorna a ogni passo, così è facile riprendere il lavoro o tornare indietro. I dettagli di ogni aspetto stanno nei documenti dedicati, elencati nell'[indice](README.md).

## In breve

La struttura del progetto per Android Studio è pronta e il repository è pubblico su GitHub. La sessione 1 è completata, verificata sul PC (22 test, APK) e pubblicata: il codice comune riconosce lo zip o il file della storia di Zork I, lo verifica con SHA-256 e ne legge l'header; i giochi supportati stanno in `supported-games.json`. Anche la sessione 2 è scritta: il gioco verificato si installa nella cartella privata (`library/<id>/story.dat` e `game.json`) e la libreria segnala i giochi da reimportare. Il prossimo passo è la lista della sessione 3.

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

## In corso

| Cosa | Chi | Note |
| --- | --- | --- |
| Revisione della documentazione | Maintainer | Lettura e commenti sui documenti in `docs/` |
| Revisione del codice delle sessioni 1 e 2 | Maintainer | Vedi [Sessione 2](14-sessione-2-libreria.md#8-come-provarla) |

## Prossimi passi

1. Chiudere le scelte aperte del tool di estrazione (vedi [Decisioni](01-decisioni.md)).
2. Fissare la release supportata di Zork II e Zork III, come fatto per Zork I.
3. Sessione 3: lista di classi da preparare.

## Decisioni aperte

L'elenco completo con opzioni e raccomandazioni è in [Decisioni](01-decisioni.md#aperte). Le più urgenti:

- quale release di Zork II e III supportare;
- dove gira l'estrattore (desktop o anche nell'app);
- lingua del README (italiano, inglese o entrambi);
- se pagare l'account Play Store (25 dollari una tantum) o pubblicare solo su F-Droid, GitHub e itch.io.

## Fasi

| Fase | Contenuto | Stato |
| --- | --- | --- |
| 0 | Struttura del progetto | Completata |
| 1 | Header e memoria | In corso (header e checksum fatti) |
| 2 | Abbreviazioni e Z-string | Da iniziare |
| 3 | Albero oggetti e dizionario | Da iniziare |
| 4 | Disassemblatore e stringhe in linea | Da iniziare |
| 5 | Mappa delle uscite e grammatica | Da iniziare |
| 6 | Esportazione e strumento desktop | Da iniziare |
| 7 | Analisi delle risorse (nessun codice) | Da iniziare |
| 8 | Esecuzione istruzioni, turno, undo, salvataggi | Da iniziare |
| 9 | Interfaccia | Da iniziare |
| 10 | Traduzione multilingua | Da iniziare |
| 11 | Illustrazioni e audio | Da iniziare |
| 12 | Pubblicazione (Play Store, itch.io) | Da iniziare |
