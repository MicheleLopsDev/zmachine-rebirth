# Sessione 2: installazione e libreria dei giochi

*Implementata il 9 dicembre 2026. Il maintainer ha scelto di non scrivere parti in questa sessione: tutto il codice è dell'assistente.*

**Obiettivo della sessione**: dopo un'importazione riuscita, il gioco viene copiato nella cartella privata dell'app e compare nella libreria. All'avvio la libreria si legge dalla cartella, senza ricalcolare lo SHA-256; se il file della storia manca, il gioco risulta "da reimportare". Tutto in codice comune; la piattaforma passa solo il percorso della cartella privata.

Riferimenti: [Avvio e importazione](11-avvio-e-importazione.md), [Formato delle risorse](13-formato-delle-risorse.md), [Sessione 1](12-sessione-1-importazione.md).

## 1. Come è fatta la cartella

```
<cartella privata>/library/
└── zork1/
    ├── story.dat        copia del file della storia verificato
    └── game.json        gioco, titolo, release, serial, SHA-256 della storia
```

- Android: `<cartella privata>` è `filesDir` dell'app (nessun permesso). Windows: la cartella dati dell'utente, decisa con l'app desktop.
- I salvataggi andranno in una cartella separata, così reimportare un gioco non li cancella.

## 2. Classi e funzioni

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:content-pack` | `FileStorage.kt` | `expect`/`actual` con `java.io.File`: leggere, scrivere, elencare cartelle, cancellare. La scrittura passa da un file temporaneo e poi lo rinomina, così un'interruzione non lascia file a metà | Facile |
| 2 | `:content-pack` | `InstalledGame.kt` | `data class` `@Serializable` di `game.json`: id, titolo, release, serial, SHA-256 della storia | Facile |
| 3 | `:content-pack` | `LibraryEntry.kt` | Un gioco della libreria con il suo stato: `READY` oppure `NEEDS_REIMPORT` (file della storia mancante) | Facile |
| 4 | `:content-pack` | `GameLibrary.kt` | `install(ImportResult.Valid)`, `list()`, `readStory(id)`, `remove(id)`. `install` accetta solo un `Valid`: così è il tipo stesso a garantire che il controllo bloccante sia già passato | Media |
| 5 | `:tools-extractor` | `Main.kt` | Nuove opzioni `--install <cartella>` (dopo l'importazione installa il gioco e stampa la libreria) e `--list <cartella>` (stampa la libreria) | Facile |

## 3. Test

| N. | Modulo | Cosa verifica | Difficoltà |
| --- | --- | --- | --- |
| 6 | `:content-pack` (`jvmTest`) | `GameLibraryTest` su una cartella temporanea: installazione, elenco, reinstallazione che sovrascrive, rimozione, file della storia mancante che dà `NEEDS_REIMPORT` | Media |
| 7 | `:content-pack` (`commonTest`) | `InstalledGameTest`: da oggetto a JSON e ritorno | Facile |
| 8 | `:content-pack` (`jvmTest`) | `FileStorageTest`: scrittura e lettura, cartella inesistente, nessun file temporaneo rimasto | Facile |

## 4. Risorse

| N. | Cosa | Dove |
| --- | --- | --- |
| 9 | Formato di `game.json` | Aggiunto alla tabella di [Formato delle risorse](13-formato-delle-risorse.md) |

## 5. Scelte

- **File con `java.io.File` dietro `expect`/`actual`**: Android e PC sono entrambi JVM, è la libreria standard e non serve una dipendenza in più. L'alternativa, kotlinx-io, non è ancora alla versione 1.0.
- **Dati del gioco installato in `game.json`**, per la regola su [Formato delle risorse](13-formato-delle-risorse.md).
- **`GameLibrary` è una classe** perché conserva il percorso della cartella; le funzioni sui file restano funzioni semplici.
- **Prima si scrive la storia e poi `game.json`**: una cartella senza `game.json` viene ignorata, quindi un'installazione interrotta non compare mai. Anche un `game.json` rovinato viene ignorato: basta reimportare.
- **Su Windows `renameTo` non sovrascrive**: si cancella prima il file vecchio. `java.nio.file.Files.move` lo farebbe in un colpo solo, ma su Android esiste solo dalla API 26 (il progetto parte dalla 23).

## 6. Fuori da questa sessione

- Selettore del file su Android e Windows, schermata della libreria (fase 9, interfaccia).
- Cartella dei salvataggi.
- Lettura di abbreviazioni, Z-string, oggetti e dizionario.

## 7. Finita quando

- `.\gradlew.bat :engine-zmachine:jvmTest :content-pack:jvmTest` passa.
- `tools-extractor <zip di Zork I> --install <cartella>` crea `library/zork1/story.dat` e `game.json` e stampa Zork I come `READY`.
- Cancellando `story.dat` e rilanciando l'elenco, Zork I risulta `NEEDS_REIMPORT`.

## 8. Come provarla

Dalla cartella del progetto, in Windows (la cartella della libreria di prova va fuori dal progetto):

```
.\gradlew.bat :content-pack:jvmTest
.\gradlew.bat :tools-extractor:run --args="..\games\zork1\originale\Zork_I_-_The_Great_Underground_Empire_1980.zip --install C:\Temp\zmr-libreria"
.\gradlew.bat :tools-extractor:run --args="--list C:\Temp\zmr-libreria"
```
