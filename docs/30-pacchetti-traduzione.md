# Pacchetti di traduzione

**Stato:** scelte fatte e codice scritto il 10 dicembre 2026; il repository [zmachine-rebirth-translations](https://github.com/MicheleLopsDev/zmachine-rebirth-translations) è pubblicato con i pacchetti italiani di Zork I, II e III (versione 1).

Il 10 dicembre 2026 il maintainer ha cambiato la decisione presa poche ore prima ([Traduzioni dentro l'app](29-traduzioni-nell-app.md)). Le traduzioni non stanno più nell'APK: diventano **pacchetti zip separati**, come le patch di traduzione amatoriali per i giochi di Steam e GOG.

## 1. Perché

- **L'app resta pulita.** Non contiene né il gioco né il suo testo, tradotto o no. Si può distribuire ovunque, senza dubbi.
- **Le traduzioni si tolgono in un attimo.** Se ci fosse una segnalazione, si cancella il pacchetto e l'app non cambia. Chi vuole giocare in italiano si crea la sua traduzione con i tool del repository, come prima.
- **Si aggiornano senza una nuova versione dell'app.** Una correzione al testo diventa un nuovo pacchetto.
- **Altri possono contribuire.** Chiunque può fare un pacchetto per un'altra lingua, con lo stesso formato.

## 2. Formato del pacchetto

Uno zip per gioco e lingua, per esempio `zork1-it-1.zip`:

| File | Contenuto |
| --- | --- |
| `pack.json` | Gioco, release, serial, lingua, versione del pacchetto, autori, licenza e nota sulla fonte |
| `strings_it.json` | I testi tradotti, come oggi |
| `LICENSE.txt` | La nota MIT del sorgente di Zork (Microsoft, 2025) e la licenza della traduzione |
| `LEGGIMI.txt` | Traduzione amatoriale e separata, come si installa, come chiederne la rimozione via email |

`pack.json`, per esempio:

```json
{
  "game": "zork1",
  "release": 88,
  "serial": "840726",
  "language": "it",
  "version": 1,
  "title": "Zork I in italiano",
  "authors": ["Michele Lops"]
}
```

Il genere degli oggetti (`objects_it.json`), le parole dei comandi (`input_it.json`) e la guida (`help_it.json`) **restano nell'app**. Non contengono testo del gioco: sono lavoro del progetto, con licenza GPL. Così il pacchetto contiene solo quello che potrebbe dover essere tolto.

L'app accetta il pacchetto solo se release e serial sono quelli del gioco installato, come fa già oggi con `strings_it.json`.## 3. Scelte del maintainer

| Scelta | Decisione |
| --- | --- |
| Dove stanno i pacchetti | Repository separato `MicheleLopsDev/zmachine-rebirth-translations`: ogni pacchetto è allegato a una release, `index.json` sta nel ramo `main` |
| Come arrivano sul telefono | **Dall'app**: sotto ogni gioco installato **Lingua** legge `index.json` e mostra le lingue per la sua versione, poi scarica il pacchetto scelto. Resta anche l'importazione a mano dello zip o del json |
| Protezione dei pacchetti | Zip normali, **senza password**: chiunque può aprirli e controllarli. Il controllo è l'impronta SHA-256 scritta nell'indice: l'app installa solo un file con la stessa impronta |
| Testi già pushati nel repository dell'app | Tolti con un nuovo commit, senza riscrivere la storia |
| Regola per tutti i giochi | Ogni LEGGIMI e README dice che la traduzione è un lavoro amatoriale e separato e che per chiederne la rimozione basta una email al maintainer |

L'app ora chiede il permesso Internet, che serve solo a questo.

## 4. Come funziona

| Cosa | Dove |
| --- | --- |
| Indirizzo dell'indice | `content-pack/.../resources/translation-source.json` |
| Indice, filtro per versione installata, controllo SHA-256 | `TranslationIndex.kt` (`parseTranslationIndex`, `packsFor`, `installDownloadedPack`) |
| Scaricamento (solo https, timeout, massimo 10 MB) | `Download.kt` e le versioni `jvm` e `android` con `HttpURLConnection` |
| Lettura del pacchetto: `pack.json` e testi devono dire lo stesso gioco, versione e lingua | `TranslationPackage.kt` (`readTranslationPackage`) |
| Importazione dello zip o del json, rimozione della traduzione di un gioco | `GameLibrary.kt` (`installTranslation`, `removeTranslation`) |
| Libreria: scelta della **Lingua** per ogni gioco (vedi [Libreria e lingue](31-libreria-e-lingue.md)) | `LibraryScreen.kt`; la rete gira su `Dispatchers.IO` |
| Creazione del pacchetto e dell'indice | estrattore: `--pack` e `--index` (`PackBuilder.kt`, testi fissi in `resources/pack/`) |
| Test | `TranslationPackageTest`, `TranslationIndexTest`, `PackBuilderTest` |

## 5. Pubblicare o togliere un pacchetto

Il README del repository delle traduzioni ha i comandi. In breve:

1. `--pack` crea `zork1-it-1.zip` da `games/zork1/catalog/strings_it.json`.
2. `--index` aggiunge il pacchetto a `index.json`, con l'indirizzo della release e l'impronta.
3. Si crea la release `zork1-it-1` con lo zip e si fa il push di `index.json`.

Per togliere un pacchetto si cancella la release e si toglie la riga da `index.json`.
