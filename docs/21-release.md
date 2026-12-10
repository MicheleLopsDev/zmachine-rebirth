# Versioni di prova

Le versioni di prova sono APK di debug pubblicati come *pre-release* nella pagina [Releases](https://github.com/MicheleLopsDev/zmachine-rebirth/releases) del repository. Servono a provare l'app sul telefono prima di una versione vera: possono contenere errori e non sono firmate per il Play Store (usano la chiave di debug di Android Studio).

## 1. Installazione

1. Dalla pagina Releases scarica sul telefono il file `zmachine-rebirth-<versione>.apk`.
2. Aprilo e, se Android lo chiede, consenti l'installazione da origini sconosciute per l'app con cui l'hai aperto (browser o gestore file).
3. Serve Android 6.0 o successivo.

Ogni release riporta l'impronta SHA-256 dell'APK, per controllare che il file scaricato sia quello giusto.

## 2. Cosa serve per giocare

L'app non contiene nessun gioco. Serve lo zip originale di Zork I nella versione supportata (release 88, serial 840726, vedi [Giochi supportati](09-giochi-supportati.md)). Si importa dal pulsante **Importa un gioco**.

## 3. La traduzione italiana

Fino alla 0.1.1-test la traduzione (`strings_it.json`) non era distribuita: ognuno la creava con i tool del repository e la importava con **Importa una traduzione**. Dalla 0.1.2-test la traduzione italiana di Zork I, II e III è dentro l'APK, con la nota MIT del sorgente di Zork (vedi [Traduzioni dentro l'app](29-traduzioni-nell-app.md)). Importare una traduzione serve ancora per provarne una nuova o un'altra lingua.

## 4. Versioni

| Versione | Data | Contenuto |
| --- | --- | --- |
| 0.1.0-test | 9 dicembre 2026 | Prima prova: Zork I in inglese e, con la traduzione importata, in italiano; salvataggi; guida `aiuto` |
| 0.1.1-test | 9 dicembre 2026 | guida "help" anche in inglese quando si gioca senza traduzione |
| 0.1.2-test | 10 dicembre 2026 (in prova) | Zork II e III; traduzione italiana dei tre giochi dentro l'app; pulsante "Cancella giochi e salvataggi" nelle impostazioni; tema e caratteri, comandi rapidi, oggetti evidenziati, mappa, nuova icona |
