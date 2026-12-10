# Pacchetti di traduzione

**Stato:** analisi, in attesa delle scelte del maintainer (10 dicembre 2026).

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
| `LEGGIMI.txt` | Come si installa e cosa fare se il pacchetto sparisce |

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

L'app accetta il pacchetto solo se release e serial sono quelli del gioco installato, come fa già oggi con `strings_it.json`. Continua ad accettare anche il solo `strings_it.json`, per chi si fa la traduzione da sé.

## 3. Scelte da fare

### 3.1 Dove stanno i pacchetti

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Repository separato** `zmachine-rebirth-translations`, con i pacchetti nelle sue release (consigliata) | Se va tolto, si toglie solo quello; il repository dell'app non contiene mai testo del gioco; altri possono proporre traduzioni lì | Un repository in più da tenere |
| B. Release del repository dell'app, con tag a parte (`traduzioni-zork1-it-1`) | Un solo posto | Una segnalazione colpirebbe il repository dell'app; i CSV di lavoro non hanno un posto naturale |

### 3.2 Come arriva il pacchetto sul telefono

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. A mano** (consigliata): si scarica lo zip dal browser e si importa con **Importa una traduzione** | Nessun permesso Internet; l'app non scarica mai testo del gioco; codice semplice | Un passo in più per l'utente |
| B. Dall'app: un pulsante scarica il pacchetto dall'indirizzo del progetto | Comodo | Permesso Internet, gestione degli errori di rete; l'app diventa il canale che distribuisce il testo |

Con l'opzione A la libreria mostra l'indirizzo della pagina dei pacchetti, in modo che l'utente sappia dove trovarli.

### 3.3 Cosa fare dei testi già su GitHub

I commit `041dc83` e `b108d86` hanno messo `strings_it.json` dei tre giochi nel repository dell'app, che è pubblico.

| Opzione | Pro | Contro |
| --- | --- | --- |
| **A. Toglierli con un nuovo commit** (consigliata) | Semplice, non riscrive niente | I file restano nella storia del repository |
| B. Riscrivere la storia e fare un push forzato | Spariscono anche dalla storia | Operazione distruttiva; chi ha già clonato li ha comunque |

## 4. Lavoro da fare, dopo le scelte

| Cosa | Dove |
| --- | --- |
| Togliere le traduzioni dall'APK, `readBundledTranslation` e la sezione Traduzioni di Informazioni | `content-pack`, `shared-ui` |
| Leggere un pacchetto zip: `pack.json`, controlli, installazione del suo `strings_<lingua>.json` | `TranslationPack.kt` / `GameLibrary.kt`, con test |
| **Importa una traduzione** accetta lo zip o il json | `LibraryScreen.kt` |
| Togliere la traduzione di un gioco, senza cancellare il gioco | `GameLibrary.kt`, `LibraryScreen.kt` |
| Comando dell'estrattore che crea il pacchetto dai file di `games/` | `tools-extractor` (`--pack`) |
| Il repository dei pacchetti, con LEGGIMI e le prime tre release | GitHub, solo con conferma scritta del maintainer |
| Documenti: decisioni, licenze, release, stato; il doc 29 diventa storia | `docs/` |
