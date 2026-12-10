# Traduzioni dentro l'app

**Superato** il 10 dicembre 2026 da [Pacchetti di traduzione](30-pacchetti-traduzione.md): le traduzioni sono state tolte dall'app. Questo documento resta come storia della scelta.

Dal 10 dicembre 2026 la traduzione italiana di Zork I, II e III (`strings_it.json`) è nelle risorse dell'app: chi importa lo zip del gioco lo trova già in italiano, senza dover creare e importare la traduzione.

## 1. La decisione

Prima la traduzione restava fuori dal repository e dall'APK, perché è tratta dal testo delle release commerciali. Il maintainer ha deciso di includerla, dopo aver fatto verificare la questione:

- il codice sorgente ZIL di Zork I, II e III è pubblicato da Microsoft con licenza MIT dal novembre 2025 (`historicalsource/zork1`, `zork2`, `zork3`), e i testi del gioco stanno in quel sorgente;
- il progetto è open source e la traduzione è un lavoro del progetto;
- da anni circolano traduzioni italiane di Zork.

La licenza MIT chiede che la nota di copyright e di permesso accompagni le copie: è in `shared-ui/.../licenses/MIT-zork.txt` e si legge nella schermata **Informazioni**, sezione Traduzioni. I file delle storie (`.dat`) restano fuori: il giocatore li importa dai suoi archivi.

## 2. Come funziona

| Cosa | Dove |
| --- | --- |
| `strings_it.json` di ogni gioco, compatto su una riga (circa 200 KB ciascuno) | `content-pack/src/commonMain/resources/translations/<gioco>/` |
| `readBundledTranslation(gioco, lingua)` | `TranslationPack.kt`: legge la traduzione dalle risorse e la accetta solo se release e serial sono quelli del gioco installato |
| Scelta della traduzione | `App.kt`: prima quella importata dal giocatore, se c'è, poi quella dentro l'app |
| Test | `BundledTranslationTest`: ogni gioco supportato ha la sua traduzione e non vale per un'altra versione |

Il pulsante **Importa una traduzione** resta: serve per provare una traduzione nuova o un'altra lingua senza ricompilare l'app.

## 3. Aggiornare la traduzione

I fogli rivisti restano in `games/<gioco>/catalog/` (fuori da git). Dopo una modifica: `--import-csv` per rifare `strings_it.json`, poi si copia in versione compatta nelle risorse:

```
python -c "import json,sys; d=json.load(open(sys.argv[1],encoding='utf-8')); json.dump(d,open(sys.argv[2],'w',encoding='utf-8'),ensure_ascii=False,separators=(',',':'))" games/zork2/catalog/strings_it.json content-pack/src/commonMain/resources/translations/zork2/strings_it.json
```
