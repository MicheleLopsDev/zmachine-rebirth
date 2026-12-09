# Formato delle risorse

*Regola decisa il 9 dicembre 2026.*

**Tutte le risorse del progetto stanno in file JSON, uno per ogni tipo di contenuto.** Il codice non contiene dati: li legge dai file. Così un dato si corregge senza toccare il codice, e chi traduce o aggiunge un gioco lavora solo sui file.

## 1. Regole

- **Un file per tipo di contenuto**: giochi supportati, stringhe, oggetti, mappa, grammatica, modelli di frase, input, crediti degli asset. Niente file unici che contengono tutto.
- **Una cartella per gioco e versione**, e dentro una cartella per lingua (vedi [Traduzione multilingua](03-traduzione-multilingua.md#3-struttura-di-un-pacchetto)).
- **Lettura e scrittura con kotlinx.serialization**: ogni file corrisponde a una `data class` con `@Serializable`, nel codice comune.
- **Nomi dei campi in inglese e in camelCase**, uguali a quelli delle proprietà Kotlin (`storySha256`, `release`).
- **Numeri esadecimali come testo** quando nei documenti si scrivono così (per esempio il checksum `"a129"`), perché JSON non ha i numeri esadecimali.
- **Le impostazioni dell'utente restano in `Properties`**: non sono risorse ma coppie chiave-valore, come deciso in [Decisioni](01-decisioni.md).

## 2. File previsti

| File | Contenuto | Modulo o cartella | Stato |
| --- | --- | --- | --- |
| `supported-games.json` | Versioni supportate: impronte, percorso della storia, release, serial, checksum | `:content-pack`, `src/commonMain/resources` | Fatto (sessione 1) |
| `game.json` | Gioco installato: id, titolo, release, serial, SHA-256 della storia | Cartella privata dell'app, `library/<id>/` | Fatto (sessione 2) |
| `saves/<id>/save.qzl`, `autosave.qzl` | Salvataggi in formato Quetzal (binario standard, non JSON) | Cartella privata dell'app | Fatto (sessione 5) |
| `saves/<id>/transcript.txt` | Testo della partita da rivedere quando si riprende | Cartella privata dell'app | Fatto (sessione 5) |
| `settings.properties` | Impostazioni, per ora l'ultima partita aperta | Cartella privata dell'app | Fatto (sessione 5) |
| `manifest.json` | Gioco, release, serial, checksum, lingue, crediti degli asset | `packs/<gioco>/` | Da fare |
| `common/game.json` | Dati dell'header | `packs/<gioco>/common/` | Da fare |
| `common/strings-index.json` | Indirizzi delle stringhe, tipo e routine di provenienza, senza testo | `packs/<gioco>/common/` | Da fare |
| `common/objects.json` | Oggetti, tipo, parole collegate | `packs/<gioco>/common/` | Da fare |
| `common/map.json` | Stanze e uscite | `packs/<gioco>/common/` | Da fare |
| `common/grammar.json` | Verbi, schemi di frase, preposizioni | `packs/<gioco>/common/` | Da fare |
| `<lingua>/strings.json`, `objects.json`, `templates.json`, `input.json` | Testo tradotto e regole della lingua | `packs/<gioco>/<lingua>/` | Da fare |
| `strings_en.json` | Testo inglese estratto dal file commerciale ([formato](18-estrazione-testi.md#2-il-formato-del-file)) | Solo in locale, in `games/<gioco>/catalog/`, escluso da git | Fatto (sessione 6) |
| `strings_<lingua>.json` | Copia tradotta di `strings_en.json`, stessi indirizzi | Per ora in locale | Formato fatto (sessione 6) |
| `<gioco>-<lingua>.csv` | Foglio di traduzione, non è una risorsa dell'app ma uno strumento di lavoro ([formato](19-foglio-di-traduzione.md#2-le-colonne)) | Solo in locale, in `games/<gioco>/catalog/` | Fatto (sessione 7) |

## 3. Come si leggono

- I file dentro un modulo (come `supported-games.json`) stanno in `src/commonMain/resources` e si leggono con `readResourceText`, una funzione `expect`/`actual` che usa il class loader di Java su Android e su PC.
- I pacchetti di traduzione arriveranno come file separati; il modo di caricarli si deciderà nella sessione che li introduce.
