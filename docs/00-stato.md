# Stato del progetto

**Ultimo aggiornamento:** 9 dicembre 2026
**Fase attuale:** fase 0, struttura del progetto per Android Studio

Questo documento dice a che punto è il progetto. Si aggiorna a ogni passo, così è facile riprendere il lavoro o tornare indietro. I dettagli di ogni aspetto stanno nei documenti dedicati, elencati nell'[indice](README.md).

## In breve

Le decisioni di fondo sono prese e la documentazione di analisi è scritta. Il repository git locale esiste con il primo commit. Lo scheletro del progetto per Android Studio è pronto e va verificato aprendolo in Android Studio. Poi si chiudono le scelte aperte sul tool di estrazione.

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

## In corso

| Cosa | Chi | Note |
| --- | --- | --- |
| Revisione della documentazione | Maintainer | Lettura e commenti sui documenti in `docs/` |

## Prossimi passi

1. Creare il repository pubblico su GitHub e fare la push (maintainer).
2. Chiudere le scelte aperte del tool di estrazione (vedi [Decisioni](01-decisioni.md)).
3. Fissare la release di ogni gioco da supportare, controllando i file scaricati da Internet Archive.
4. Fase 0: aprire il progetto in Android Studio, sincronizzare Gradle, eseguire il test segnaposto e l'app sul telefono.
5. Prima della fase 1: lista di classi e risorse da implementare, su cui il maintainer sceglie le sue parti.

## Decisioni aperte

L'elenco completo con opzioni e raccomandazioni è in [Decisioni](01-decisioni.md#aperte). Le più urgenti:

- quale release di Zork I, II e III supportare;
- dove gira l'estrattore (desktop o anche nell'app);
- lingua del README (italiano, inglese o entrambi);
- se pagare l'account Play Store (25 dollari una tantum) o pubblicare solo su F-Droid, GitHub e itch.io.

## Fasi

| Fase | Contenuto | Stato |
| --- | --- | --- |
| 0 | Struttura del progetto | In corso: scheletro creato, da verificare in Android Studio |
| 1 | Header e memoria | Da iniziare |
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
