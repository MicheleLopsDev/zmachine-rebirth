# Sessione 1: importazione di un gioco

*Implementata il 9 dicembre 2026. Il maintainer ha scelto di non scrivere parti in questa sessione: tutto il codice è dell'assistente ed è in revisione.*

**Obiettivo della sessione**: dato lo zip di Zork I (o il file della storia già estratto), il codice comune lo verifica con SHA-256, estrae solo il file della storia e ne legge l'header. Il controllo è bloccante: o il gioco è valido, o si ottiene un errore chiaro. Lo stesso codice gira su Android e su PC, e l'estrattore da riga di comando lo usa per stampare il risultato.

Riferimenti: [Giochi supportati](09-giochi-supportati.md), [Analisi dell'archivio di Zork I](10-analisi-archivio-zork1.md), [Avvio e importazione](11-avvio-e-importazione.md).

## 1. Classi e funzioni

Il maintainer sceglie quali scrivere: per quelle riceve una traccia (cosa fa, ingressi e uscite, casi limite, casi di test) e poi una revisione. Il resto lo implementa l'assistente.

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:engine-zmachine` | `StoryHeader.kt` | `data class` con i campi dell'header e la funzione che li legge da un `ByteArray` (versione, release, serial, puntatori, lunghezza dichiarata) | Facile |
| 2 | `:engine-zmachine` | `StoryChecksum.kt` | Calcola il checksum del file della storia usando la lunghezza dell'header, non quella del file | Facile |
| 3 | `:content-pack` | `Sha256.kt` | `expect` della funzione che calcola lo SHA-256 in esadecimale, con le due `actual` (Android e JVM) su `MessageDigest` | Facile |
| 4 | `:content-pack` | `ZipEntryReader.kt` | `expect` della funzione che legge una sola voce di uno zip dato il percorso, con le due `actual` su `ZipInputStream` | Facile |
| 5 | `:content-pack` | `SupportedGames.kt` | `data class` delle versioni supportate e lettura di `supported-games.json`; `ResourceReader.kt` (`expect`/`actual`) legge il file dalle risorse del modulo | Facile |
| 6 | `:content-pack` | `ImportResult.kt` | `sealed class` con i due esiti: gioco valido oppure errore con motivo (zip sconosciuto, voce mancante, storia diversa, header non corrispondente) | Facile |
| 7 | `:content-pack` | `GameImporter.kt` | Il flusso bloccante: riconosce se il file è uno zip o una storia, applica i controlli in ordine e restituisce un `ImportResult` | Media |
| 8 | `:tools-extractor` | `Main.kt` | Legge il file indicato, chiama `GameImporter` e stampa esito e header | Facile |

## 2. Test

| N. | Modulo | Cosa verifica | Difficoltà |
| --- | --- | --- | --- |
| 9 | `:engine-zmachine` | `StoryHeaderTest`: lettura di un header costruito a mano nel test (64 byte) | Facile |
| 10 | `:engine-zmachine` | `StoryChecksumTest`: checksum su dati piccoli, e caso con file più lungo della lunghezza dichiarata | Facile |
| 11 | `:content-pack` | `Sha256Test`: valori di riferimento noti (per esempio la stringa "abc"); `SupportedGamesTest`: lettura del JSON | Facile |
| 12 | `:content-pack` (`jvmTest`) | `GameImporterTest`: zip con impronta sbagliata, voce mancante, storia valida | Media |
| 13 | `:content-pack` (`jvmTest`) | `ZorkOneArchiveTest` sul file reale di Zork I: gira solo se il percorso dello zip è indicato in `local.properties`, altrimenti scrive nel log che è saltato | Media |

I test 12 e 13 stanno in `jvmTest` perché costruiscono o leggono file con le classi Java (`ZipOutputStream`, `File`).

## 3. Risorse

| N. | Cosa | Dove |
| --- | --- | --- |
| 14 | Valori di Zork I (impronte, percorso, release, serial, checksum) | `content-pack/src/commonMain/resources/supported-games.json`, presi da [Giochi supportati](09-giochi-supportati.md) (vedi [Formato delle risorse](13-formato-delle-risorse.md)) |
| 15 | Proprietà locale con il percorso dello zip per il test 13 | `local.properties` (già escluso da git), per esempio `zmr.zork1.zip=games/zork1/originale/...` |

## 4. Fuori da questa sessione

- Copia del gioco nella cartella privata dell'app e libreria dei giochi (sessione successiva).
- Selettore del file su Android e Windows e interfaccia di importazione.
- Lettura di abbreviazioni, Z-string, oggetti e dizionario.

## 5. Finita quando

- `.\gradlew.bat :engine-zmachine:jvmTest :content-pack:jvmTest` passa.
- `tools-extractor` sullo zip di Zork I stampa "valido", release 88, serial 840726, checksum `a129`.
- Uno zip diverso o modificato viene rifiutato con un messaggio chiaro.

## 6. Come provarla

Dalla cartella del progetto, in Windows:

```
.\gradlew.bat :engine-zmachine:jvmTest :content-pack:jvmTest
.\gradlew.bat :tools-extractor:run --args="..\games\zork1\originale\Zork_I_-_The_Great_Underground_Empire_1980.zip"
```

Il percorso passato all'estrattore è relativo alla cartella `tools-extractor`. Su Zork I deve stampare `Valido`, release 88, serial 840726, checksum `a129`; su uno zip diverso stampa `Rifiutato` con il motivo.

## 7. Scelte fatte nell'implementazione

- `importGame` è una funzione e non una classe: non ha stato da conservare.
- `ImportResult.Rejected` contiene solo il motivo (`RejectReason`); il messaggio per l'utente lo sceglie chi mostra il risultato, così potrà essere tradotto.
- `:content-pack` espone `:engine-zmachine` con `api`, perché `ImportResult.Valid` contiene uno `StoryHeader`.
- Il file della storia già estratto viene riconosciuto perché non inizia con la firma degli zip (`PK`).
- I giochi supportati stanno in `supported-games.json` e non nel codice, per la regola su [Formato delle risorse](13-formato-delle-risorse.md). Il checksum è scritto come testo esadecimale (`"a129"`).
- Il task `run` dell'estrattore imposta l'output in UTF-8, altrimenti su Windows le lettere accentate si perdono.
