# Tool di estrazione

Il primo strumento del progetto è un **estrattore in Kotlin** (`:tools-extractor`). Legge il file `.z3` dell'utente e produce un catalogo con stringhe, oggetti, stanze e uscite, dizionario e grammatica dei verbi. Da questo catalogo partono la traduzione, l'automap e la scelta delle illustrazioni.

## 1. Vincoli

- Il file di gioco è quello dell'utente e non viene mai distribuito.
- Il testo inglese estratto resta in locale. Nel repository finiscono solo indirizzi, struttura e traduzioni.
- Perimetro iniziale: Zork I, II e III, tutti Z-Machine v3.
- L'estrattore usa gli stessi lettori del motore (header, Z-string, oggetti, dizionario): ciò che si scrive per i tool si ritrova nell'interprete.

## Dove mettere i file di gioco

I file scaricati vanno nella cartella `games/` del progetto, che git ignora (tranne il suo `LEGGIMI.md`):

```
games/
├── LEGGIMI.md
├── zork1/
│   ├── originale/   ← quello che hai scaricato, così com'è (zip, immagini disco, manuali)
│   └── story/       ← solo il file della storia estratto (.z3 o .DAT)
├── zork2/
└── zork3/
```

L'estrattore riceve come argomento lo zip in `originale/` oppure il file in `story/`, lo verifica con le impronte di [Giochi supportati](09-giochi-supportati.md) e scrive i suoi risultati in `catalog-local/`, anch'esso ignorato.

## 2. Cosa contiene un file .z3 e cosa estrarre

Tutto si raggiunge dai puntatori dell'header (primi 64 byte), tranne la grammatica dei verbi, che è una convenzione di Infocom senza puntatore standard.

| Area | Come si raggiunge | Cosa estraiamo | A cosa serve |
| --- | --- | --- | --- |
| Header | Primi 64 byte | Versione, release, serial, checksum, puntatori | Riconoscere il gioco e il pacchetto giusto |
| Abbreviazioni | Puntatore nell'header | 96 frammenti di testo riusati | Necessarie per decodificare ogni stringa |
| Stringhe nelle routine | Solo disassemblando il codice | Testo e indirizzo di ogni stampa in linea | Catalogo da tradurre (la parte più grande) |
| Stringhe in alta memoria | Indirizzi trovati nel codice | Testo e indirizzo di ogni stringa separata | Catalogo da tradurre |
| Albero degli oggetti | Puntatore nell'header | Nome breve, padre, figli, 32 attributi, proprietà | Stanze, oggetti, contenitori, uscite |
| Dizionario | Puntatore nell'header | Parole (max 6 caratteri in v3) e loro dati | Mappa dei comandi |
| Variabili globali | Puntatore nell'header | 240 globali, la prima è la stanza corrente | Posizione del giocatore |
| Grammatica dei verbi | Tabelle Infocom, da individuare | Verbi, schemi di frase, preposizioni, routine azione | Barra dei verbi, validazione dei comandi |

## 3. Struttura di interazione dei giochi Infocom

Il parser di Zork è scritto in ZIL dentro il gioco. Un comando segue sempre lo stesso percorso:

1. **Divisione in parole**: ogni parola viene cercata nel dizionario, che la classifica come verbo, nome, aggettivo, preposizione o direzione.
2. **Riconoscimento della sintassi**: ogni verbo ha uno o più schemi ("verbo + oggetto", "verbo + oggetto + con + oggetto"), ognuno collegato a una routine azione.
3. **Risoluzione degli oggetti**: il parser cerca gli oggetti visibili il cui nome e aggettivi corrispondono.
4. **Catena di esecuzione**: pre-azione, poi la routine dell'oggetto, poi l'azione generica del verbo. La prima che gestisce il comando interrompe la catena.

### Uscite delle stanze

Le uscite sono proprietà di direzione sull'oggetto stanza. Secondo le convenzioni ZIL, da verificare sul sorgente MIT, il tipo si riconosce dalla lunghezza della proprietà:

| Tipo di uscita | Significato | Ricostruibile senza giocare? |
| --- | --- | --- |
| Diretta | Porta sempre a una stanza | Sì |
| Bloccata | Stampa solo un messaggio | Sì, con il messaggio |
| Condizionata | Aperta se una variabile globale è vera | Sì, con la condizione |
| Con porta | Aperta se un oggetto porta è aperto | Sì, con la porta |
| Con routine | Decide una routine del gioco | No, serve il gioco in esecuzione o il sorgente MIT |

Le proprietà dei sinonimi e degli aggettivi di ogni oggetto dicono quale parola inviare al parser quando il giocatore tocca un'icona.

## 4. Strumenti esistenti

Servono come **termine di confronto per i test**, non come dipendenze.

| Strumento | Cosa fa | Linguaggio e licenza | Ruolo nel progetto |
| --- | --- | --- | --- |
| [txd](https://www.ifwiki.org/Txd) (ztools) | Disassembla e stampa tutte le stringhe | C, licenza da verificare | Confronto per routine e stringhe |
| infodump (ztools) | Header, oggetti, albero, grammatica, dizionario | C, licenza da verificare | Confronto per oggetti, dizionario e grammatica |
| [ZDevtools](https://cspiegel.github.io/zdevtools/print.html) (zd, za) | Disassemblatore e assemblatore | C, licenza da verificare | Secondo confronto per il disassemblaggio |
| [ZILF](https://www.ifwiki.org/ZILF) 1.10 | Compilatore ZIL con assemblatore ZAPF | C#, GPL3 | Compilare il sorgente MIT in locale per i test, mai distribuito |
| Sorgente MIT di Zork I-III | Codice ZIL originale | ZIL, MIT | Nomi di oggetti, verbi e routine; testo inglese pubblicabile |

Il sorgente MIT corrisponde alle build "final-dev", non esattamente alle release su Internet Archive: le differenze si gestiscono con un allineamento, non con una corrispondenza uno a uno.

## 5. Fasi interne dell'estrattore

1. **Identificazione**: header, checksum, versione, release, serial.
2. **Testo di base**: abbreviazioni e tabella dei caratteri.
3. **Oggetti**: albero, attributi, proprietà; classificazione in stanze, oggetti prendibili, altri.
4. **Dizionario**: parole e loro tipo.
5. **Disassemblatore**: parte dalla routine iniziale e segue tutte le chiamate; raccoglie routine, stringhe in linea con indirizzo, indirizzi delle stringhe separate e grafo delle chiamate.
6. **Mappa**: decodifica delle uscite nei cinque tipi.
7. **Grammatica**: tabelle dei verbi collegate alle routine azione.
8. **Esportazione** dei file (sezione 6).

L'estrattore è un target JVM desktop con un `main`, lanciato da Android Studio con il percorso del file `.z3` come argomento.

## 6. File prodotti

| File | Contenuto | Dove finisce |
| --- | --- | --- |
| `games/<gioco>/catalog/strings_en.json` | Indirizzo, tipo e testo inglese di ogni stringa ([sessione 6](18-estrazione-testi.md)) | Solo in locale, escluso dal repo |
| `common/game.json` | Versione, release, serial, checksum | Repo |
| `common/strings-index.json` | Indirizzi con tipo e routine di provenienza, senza testo | Repo |
| `common/objects.json` | Numero oggetto, tipo, parole del dizionario collegate | Repo |
| `common/map.json` | Stanze e uscite con tipo, condizione o porta | Repo |
| `common/grammar.json` | Verbi, schemi di frase, preposizioni | Repo |

I file per lingua sono descritti in [Traduzione multilingua](03-traduzione-multilingua.md).

Uno strumento di allineamento cerca, per ogni stringa del file, il testo più simile nel sorgente MIT: il traduttore lavora così su un riferimento pubblicabile.

## Fonti

- [IFWiki, txd e ztools](https://www.ifwiki.org/Txd)
- [ZDevtools, manuale](https://cspiegel.github.io/zdevtools/print.html)
- [IFWiki, ZILF](https://www.ifwiki.org/ZILF)
