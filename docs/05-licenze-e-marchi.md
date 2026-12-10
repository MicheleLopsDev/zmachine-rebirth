# Licenze e marchi

*Aggiornato al 9 dicembre 2026. Questo documento non è una consulenza legale.*

> Il progetto non distribuisce file di gioco e non si assume alcuna responsabilità sui file che gli utenti si procurano. Il controllo con SHA-256 (vedi [Giochi supportati](09-giochi-supportati.md)) è solo tecnico.

## 1. Il progetto

Z-Machine Rebirth è distribuito sotto **GPLv3**, come ScummVM. Chi modifica e ridistribuisce il progetto deve rilasciare anche il proprio codice sotto la stessa licenza.

## 2. Cosa è libero di Zork

A novembre 2025 Microsoft ha rilasciato sotto **licenza MIT il codice sorgente ZIL** di Zork I, II e III, nei repository `historicalsource/zork1`, `zork2` e `zork3` su GitHub.

Sono esclusi in modo esplicito:

- i **marchi** e i brand, che restano ai rispettivi proprietari;
- il **packaging** e i materiali di marketing;
- tutto ciò che non è codice sorgente di questi titoli.

Le versioni nel repository sono build "final-dev", non le release vendute da Infocom.

## 3. Cosa NON è libero

- Le **release commerciali** dei giochi (i file `.z3` venduti all'epoca) non sono coperte dalla licenza MIT, anche se sono scaricabili gratuitamente da Internet Archive.
- Il **marchio "Zork"** e il marchio **"Return to Zork"** non sono liberi.

## 4. Conseguenze per il progetto

| Regola | Perché |
| --- | --- |
| Nessun file di gioco nel repository o nell'app | Le release commerciali non sono libere |
| Nessun download automatico né link diretto ai file commerciali; ammessi i link ai negozi (GOG, Steam), ai sorgenti MIT e alla home di Internet Archive | La responsabilità del file resta a chi lo scarica |
| Il testo inglese estratto dal file commerciale resta in locale | È testo del gioco commerciale |
| Le traduzioni si basano sul testo del sorgente MIT | È testo liberamente utilizzabile. Le traduzioni sono pacchetti amatoriali separati dall'app, con la nota MIT in ogni pacchetto e la rimozione su richiesta via email ([Pacchetti di traduzione](30-pacchetti-traduzione.md)) |
| "Zork" non compare nel nome né nel logo del progetto | È un marchio |
| Si può scrivere "compatibile con Zork I-III" in modo descrittivo | Uso nominativo del nome, senza suggerire affiliazione |
| Ogni asset grafico o audio ha crediti e licenza nel `manifest.json` | Tracciabilità delle fonti libere |
| Asset da archivi open source, IA solo come alternativa | Vedi sezione 5 |

## 5. Licenze degli asset

Le risorse (illustrazioni, icone, audio) si recuperano **prima di tutto da archivi open source**. Solo quando non si trova nulla di adatto si **generano con l'IA**.

| Licenza dell'asset | Si può usare? | Condizioni |
| --- | --- | --- |
| Pubblico dominio, CC0 | Sì, scelta preferita | Nessuna; i crediti si mettono comunque |
| CC BY | Sì | Crediti obbligatori (autore, fonte, licenza) |
| CC BY-SA | Sì, con attenzione | Crediti, e le modifiche all'asset restano CC BY-SA |
| OFL (font) | Sì | Il font resta OFL |
| CC BY-NC, CC BY-ND | No | Limiti su uso o modifiche: creano problemi con store e GPL |
| Licenza non indicata | No | Senza licenza scritta non si può usare |

### Asset generati con l'IA

- Si usano solo strumenti i cui termini permettono l'uso libero e la ridistribuzione del risultato, senza costi aggiuntivi.
- Ogni asset generato è marcato nel `manifest.json` (strumento usato, data) e rilasciato come CC0 per quanto possibile.
- Non si generano immagini che imitano grafiche, personaggi o copertine dei giochi originali.

### Tracciabilità

Ogni asset ha nel `manifest.json`: file, autore, fonte (URL), licenza, ed eventuali modifiche. La schermata "Informazioni" dell'app li mostra tutti.

### Caratteri inclusi nell'app

| Carattere | Licenza | Nome riservato | Fonte |
| --- | --- | --- | --- |
| JetBrains Mono | OFL 1.1 | Nessuno | https://github.com/JetBrains/JetBrainsMono |
| IBM Plex Mono | OFL 1.1 | "Plex" | https://github.com/IBM/plex |
| Literata | OFL 1.1 | Nessuno | https://github.com/googlefonts/literata |
| Atkinson Hyperlegible Next | OFL 1.1 | Nessuno | https://github.com/googlefonts/atkinson-hyperlegible-next |
| OpenDyslexic | OFL 1.1 | "OpenDyslexic" | https://github.com/antijingoist/opendyslexic |

Per ogni carattere ci sono quattro file (normale, grassetto, corsivo, grassetto corsivo). I file non sono modificati (è cambiato solo il nome del file, non quello del carattere). Il testo di ogni licenza sta in `shared-ui/src/commonMain/resources/licenses/` e si legge nella schermata Informazioni. Dettagli in [Tema e caratteri](22-tema-e-caratteri.md).

## 6. Strumenti di terze parti

| Strumento | Licenza | Uso nel progetto |
| --- | --- | --- |
| ZILF | GPL3 | Solo in locale, per compilare il sorgente MIT nei test |
| ztools (txd, infodump) | Da verificare | Solo in locale, come confronto nei test |
| ZDevtools | Da verificare | Solo in locale, come confronto nei test |

Nessuno di questi strumenti viene incluso nel progetto.

## Fonti

- [Microsoft Open Source Blog, rilascio di Zork I-III](https://opensource.microsoft.com/blog/2025/11/20/preserving-code-that-shaped-generations-zork-i-ii-and-iii-go-open-source/)
- [Zarf, Zork is now open source](https://blog.zarfhome.com/2025/11/zork-is-open-source)
- [The Register](https://www.theregister.com/2025/11/21/microsoft_zork_source/)
- [IFWiki, ZILF](https://www.ifwiki.org/ZILF)
