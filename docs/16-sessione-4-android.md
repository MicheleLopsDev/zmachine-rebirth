# Sessione 4: Zork I sull'app Android

*Implementata il 9 dicembre 2026 su richiesta del maintainer ("arrivare ad avviare la prima versione di Zork su Android, non ancora tradotta"). Tutto il codice è dell'assistente.*

**Obiettivo della sessione**: dall'app si sceglie lo zip di Zork I (memoria interna o SD), l'app lo verifica e lo installa, e lo si gioca in inglese su una schermata con il testo, la riga di stato e il campo per i comandi.

## 1. Classi e risorse

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:shared-ui` | `App.kt` | Sceglie tra libreria e partita; riceve dalla piattaforma la libreria e il modo di scegliere un file | Facile |
| 2 | `:shared-ui` | `LibraryScreen.kt` | Elenco dei giochi installati, pulsante "Importa un gioco", messaggio di esito della verifica | Facile |
| 3 | `:shared-ui` | `GameScreen.kt` | Testo del gioco che scorre, riga di stato, campo del comando con invio da tastiera o pulsante | Media |
| 4 | `:shared-ui` | `SimpleButton.kt` | Un pulsante fatto solo con foundation | Facile |
| 5 | `:shared-ui` | `UiText.kt` e `resources/ui-it.json` | Testi dell'interfaccia in JSON, uno per lingua | Facile |
| 6 | `:app` | `MainActivity.kt` | Selettore di sistema (Storage Access Framework, nessun permesso) e libreria in `filesDir` | Facile |
| 7 | `:app` | `AndroidManifest.xml` | `configChanges` per non perdere la partita ruotando il telefono; `adjustResize` per la tastiera | Facile |

## 2. Scelte

- **Solo Compose foundation, senza Material**: meno dipendenze; l'aspetto è volutamente semplice. Material 3 si potrà aggiungere con la fase 9 (interfaccia).
- **Il selettore del file sta nell'Activity**: è l'unica parte specifica di Android. L'interfaccia comune riceve una funzione `pickFile` e il contenuto del file come `ByteArray`.
- **Ruotare il telefono non ricrea l'Activity** (`configChanges`): l'interprete non ha ancora i salvataggi, quindi ricrearla farebbe perdere la partita.
- **I testi dell'interfaccia sono in `ui-it.json`**, per la regola su [Formato delle risorse](13-formato-delle-risorse.md). Il gioco resta in inglese.

## 3. Limiti noti

- Salvataggio e caricamento rispondono "Failed." (arriveranno con il formato Quetzal).
- Se si chiude l'app la partita ricomincia dall'inizio.
- Nessuna traduzione: il gioco è in inglese.

## 4. Come provarla

1. Copiare sul telefono lo zip `Zork_I_-_The_Great_Underground_Empire_1980.zip`.
2. Da Android Studio avviare la configurazione `app` sul telefono, oppure installare `app\build\outputs\apk\debug\app-debug.apk`.
3. Nell'app: "Importa un gioco", scegliere lo zip; compare "Gioco installato: Zork I". Toccare il titolo per giocare.
