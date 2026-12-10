# Versioni di prova

Le versioni di prova sono APK di debug pubblicati come *pre-release* nella pagina [Releases](https://github.com/MicheleLopsDev/zmachine-rebirth/releases) del repository. Servono a provare l'app sul telefono prima di una versione vera: possono contenere errori e non sono firmate per il Play Store (usano la chiave di debug di Android Studio).

## 1. Installazione

1. Dalla pagina Releases scarica sul telefono il file `zmachine-rebirth-<versione>.apk`.
2. Aprilo e, se Android lo chiede, consenti l'installazione da origini sconosciute per l'app con cui l'hai aperto (browser o gestore file).
3. Serve Android 6.0 o successivo.

Ogni release riporta l'impronta SHA-256 dell'APK, per controllare che il file scaricato sia quello giusto.

## 1b. Versione per PC (Windows)

Dalla 0.1.4-test la release contiene anche `z-machine-rebirth-<versione>-windows.zip`: si scompatta in una cartella qualunque e si lancia `Z-Machine Rebirth.exe`. Java è incluso, non si installa nulla. Il programma non è firmato, quindi Windows può mostrare "Windows ha protetto il PC": si sceglie **Ulteriori informazioni** e poi **Esegui comunque**. Partite e traduzioni stanno in `%APPDATA%\ZMachineRebirth` (vedi [Versione per PC](36-versione-pc.md)).

## 2. Cosa serve per giocare

L'app non contiene nessun gioco. Serve lo zip originale di Zork I nella versione supportata (release 88, serial 840726, vedi [Giochi supportati](09-giochi-supportati.md)). Nella libreria ci sono i segnaposto dei giochi supportati: si tocca quello del gioco e si sceglie il suo zip.

## 3. La traduzione italiana

Fino alla 0.1.1-test la traduzione (`strings_it.json`) non era distribuita: ognuno la creava con i tool del repository e la importava con **Importa una traduzione**. Dalla 0.1.2-test le traduzioni sono pacchetti zip amatoriali in un repository separato: sotto ogni gioco **Lingua** mostra quelle disponibili e le scarica, oppure si importano a mano (vedi [Pacchetti di traduzione](30-pacchetti-traduzione.md)). L'APK non contiene testo dei giochi.

## 4. Versioni

| Versione | Data | Contenuto |
| --- | --- | --- |
| 0.1.0-test | 9 dicembre 2026 | Prima prova: Zork I in inglese e, con la traduzione importata, in italiano; salvataggi; guida `aiuto` |
| 0.1.1-test | 9 dicembre 2026 | guida "help" anche in inglese quando si gioca senza traduzione |
| 0.1.2-test | 10 dicembre 2026 | Zork II e III; libreria con i segnaposto dei giochi e lingua per gioco dai pacchetti di traduzione separati; togli un gioco e cancella tutto; accordo degli aggettivi con le desinenze tra graffe (serve per i pacchetti v2); scelta rapida degli oggetti; pannello + che si chiude dopo un tocco; campanellini e testo animato con le stelline; tema e caratteri, comandi rapidi, oggetti evidenziati, mappa, nuova icona |
| 0.1.3-test | 10 dicembre 2026 | Accordo con l'oggetto del comando ("È già aperta", "Presa"); più nomi colorati; tornando all'inglese la traduzione resta sul telefono |
| 0.1.4-test | 10 dicembre 2026 | Prima versione per PC (Windows, zip portabile); Invio e frecce su e giù per i comandi con una tastiera; testi della libreria senza "tocca" |
