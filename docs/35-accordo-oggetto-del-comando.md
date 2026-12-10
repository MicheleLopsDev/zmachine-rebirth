# Accordo con l'oggetto del comando e ultime rifiniture

**Stato:** fatto (10 dicembre 2026). Pacchetti di traduzione v3 e release 0.1.3-test pubblicati.

Il maintainer ha chiesto di chiudere quello che restava prima della versione PC: gli accordi rimasti, i nomi che non si colorano e la scelta della lingua.

## 1. Risposte senza il nome dell'oggetto

"Preso.", "È già aperto.", "Chiuso." non scrivono l'oggetto, quindi le graffe di [docs/32](32-accordo-e-scelta-oggetti.md) non avevano un genere da usare. Ora, se nella frase non è stato scritto nessun oggetto, vale l'oggetto del comando: "apri cassetta" e poi "È già apert{o|a|i|e}." diventa "È già aperta.".

- Il parser di ogni gioco tiene l'oggetto del comando in una variabile globale. L'ho trovata provando il gioco: dopo "open mailbox", "take leaflet" e così via, si cercano le variabili che valgono l'oggetto nominato, e che tornano a 0 con "inventario" e "guarda".
- Le variabili sono in `supported-games.json`, campo `directObjectVariable`: 134 per Zork I, 159 per Zork II, 186 per Zork III.
- `ZMachine.directObjectVariable` la legge; `printText` usa il suo genere quando la frase non ha un oggetto.
- Testi con le graffe: "Taken.", "(Taken)", "Dropped.", "Closed.", "Opened.", "It is already open/closed/on/off.", e in Zork I "It is securely anchored.".

## 2. Nomi che non si colorano

Il motore cercava le parole italiane solo per l'ultima parola inglese del nome ("letters" in "cake frosted with red letters"). Ora, se quella non ha traduzioni, prova le altre parole del nome, dalla prima ("cake", quindi "torta"). In Zork III il testo del biglietto diceva "bigliettino": ora dice "biglietto". I pochi casi rimasti sono oggetti di scena (soffio d'aria, oggetto casuale).

## 3. Lingua

Scegliendo **English** sotto un gioco la traduzione non si cancella più: resta sul telefono. Tornando all'italiano si scarica la versione più recente; senza rete si riprende quella già sul telefono, e quando l'elenco dei pacchetti non si carica compare **Italiano (sul telefono)**. `GameLibrary.chooseLanguage` sceglie la lingua senza scaricare.

## 4. Pacchetti v3

Le correzioni dei punti 1 e 2 sono nei fogli rivisti e nei pacchetti `zorkN-it-3.zip`. Vanno pubblicati con l'app che legge `directObjectVariable`: con le app precedenti "Pres{o|a|i|e}" diventa sempre "Preso", come prima.

Provato sul Razr: "È già aperta.", "Chiusa.", "È già chiusa." per la cassetta.
