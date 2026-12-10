# Pagina su itch.io

**Stato:** pronta da incollare (10 dicembre 2026). La pagina va creata dal maintainer con il suo account: itch.io chiede l'accesso e una verifica anti bot, che l'assistente non può fare.

Immagini in [`docs/itch/`](itch/): copertina 630×500 e quattro schermate 1280×800, fatte con l'app vera (Zork I in italiano, tema chiaro e scuro, pannello +, libreria).

## 1. Come crearla

1. Accedi a itch.io e apri **Dashboard → Create new project** (`https://itch.io/game/new`).
2. Compila i campi come nella tabella sotto.
3. **Uploads**: carica `z-machine-rebirth-0.1.4-test-windows.zip` (dalla [release 0.1.4-test](https://github.com/MicheleLopsDev/zmachine-rebirth/releases/tag/v0.1.4-test) o da `desktop/build/dist/`) e spunta **Windows**. Facoltativo: carica anche l'APK e spunta **Android**.
4. **Cover image**: `docs/itch/0-copertina.png`. **Screenshots**: le altre quattro immagini.
5. **Visibility**: prima **Draft**, controlla l'anteprima, poi **Public**.

## 2. Campi

| Campo | Valore |
| --- | --- |
| Title | Z-Machine Rebirth |
| Project URL | `michelelopsdev.itch.io/z-machine-rebirth` |
| Short description or tagline | Le avventure testuali classiche della Z-Machine, con traduzioni amatoriali in italiano |
| Classification | Giochi (così si può scegliere il genere Interactive Fiction; i giochi non sono inclusi) |
| Kind of project | Downloadable |
| Release status | In development |
| Pricing | Gratis |
| Genre | Interactive Fiction |
| Tags | `text-based`, `text-adventure`, `retro`, `parser`, `italian`, `open-source`, `classic`, `singleplayer` |
| AI generation disclosure | Yes: codice, testi della revisione e schermate sono fatti con l'aiuto dell'IA |
| Nome personalizzato | `app` (itch.io scrive "app" al posto di "game") |
| Languages | Italian, English |
| Inputs | Keyboard, Mouse |
| Accessibility | Configurable controls? no; Color-blind friendly? no; High-contrast: sì (temi controllati con il contrasto WCAG); Subtitles: no. Scegli quelli che ti sembrano giusti |
| Source code | `https://github.com/MicheleLopsDev/zmachine-rebirth` |
| Community | Comments |

## 3. Descrizione (da incollare)

```
Z-Machine Rebirth è un interprete gratuito e open source (GPLv3) per le avventure testuali della Z-Machine, la macchina virtuale delle avventure Infocom degli anni '80.

I giochi NON sono inclusi: si importano gli zip originali nelle versioni supportate (Zork I release 88, Zork II release 48, Zork III release 17). Il programma controlla l'impronta SHA-256 dello zip.

COSA FA
- Gioca in inglese, oppure in italiano con le traduzioni amatoriali scaricabili dall'app (pacchetti separati, rimovibili).
- Comandi in italiano, articoli e aggettivi accordati al genere degli oggetti.
- Oggetti evidenziati e cliccabili, pannello + con rosa dei venti e comandi comuni, comando "mappa".
- Tema chiaro, scuro o di sistema; cinque caratteri liberi (OFL), tra cui uno ad alta leggibilità e uno per la dislessia.
- Salvataggio automatico dopo ogni comando; save e restore classici.
- Invio per mandare il comando, frecce su e giù per ritrovare i precedenti.

INSTALLAZIONE (Windows)
Scompatta lo zip in una cartella qualunque e lancia "Z-Machine Rebirth.exe". Java è incluso, non serve installare nulla.
Il programma non è firmato: se Windows mostra "Windows ha protetto il PC", scegli "Ulteriori informazioni" e poi "Esegui comunque".
Partite e traduzioni stanno in %APPDATA%\ZMachineRebirth: aggiornando il programma restano.

Esiste anche la versione Android (APK) nella pagina delle release su GitHub.

È una versione di prova: possono esserci errori. Segnalazioni nelle Issues su GitHub.

Zork è un marchio dei rispettivi proprietari. Z-Machine Rebirth non è affiliato né approvato da loro.
Codice sorgente: https://github.com/MicheleLopsDev/zmachine-rebirth
```

## 4. Regole

- Il titolo non contiene "Zork"; nella descrizione Zork compare solo per dire con quali file è compatibile (vedi [Distribuzione](07-distribuzione.md)).
- Nessun file di gioco nella pagina né negli upload.
- Ogni zip caricato corrisponde a una release con tag su GitHub (GPLv3).
