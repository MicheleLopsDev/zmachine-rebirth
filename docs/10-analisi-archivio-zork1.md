# Analisi dell'archivio di Zork I

*Analisi del 9 dicembre 2026 sull'archivio della versione supportata (vedi [Giochi supportati](09-giochi-supportati.md)). Nessun file dell'archivio è stato eseguito: sono stati solo letti come dati.*

Dell'archivio serve **un solo file**: `zork1/data/zork1.dat`, il file della storia. Tutto il resto sono programmi DOS per far girare il gioco su un PC dell'epoca, un salvataggio e file di avvio, e si scarta.

## 1. Contenuto dell'archivio

| File | Byte | Cos'è | Decisione |
| --- | --- | --- | --- |
| `zork1/data/zork1.dat` | 92.160 | **File della storia** Z-Machine v3, release 88, serial 840726 | **Si usa**: è il gioco |
| `zork1/_zork1.com` | 11.402 | Interprete originale Infocom per MS-DOS ("Interpreter Version M2") | Si scarta: è proprio ciò che il progetto sostituisce |
| `zork1/frotz.exe` | 129.024 | Frotz 2.40 per DOS, interprete libero degli anni '90 | Si scarta. Come riferimento per i test si usa una versione moderna di Frotz, non questo eseguibile |
| `zork1/CWSDPMI.EXE` | 20.473 | Estensore di memoria DOS necessario a `frotz.exe` | Si scarta |
| `zork1/nnansi.com` | 5.221 | Driver ANSI per lo schermo DOS | Si scarta |
| `zork1/zork1.bat` | 59 | Avvia l'interprete Infocom con il driver ANSI | Si scarta |
| `runme.bat` | 34 | Avvia `frotz.exe data/zork1.dat` (aggiunto da chi ha caricato l'archivio nel 2015) | Si scarta |
| `zork1/setup.inf` | 3 | Tre caratteri di configurazione del vecchio installer | Si scarta |
| `zork1/save/zork1.dat` | 12.883 | Un salvataggio di partita in formato DOS, di provenienza sconosciuta | Si scarta: non è la storia e non è in formato Quetzal |

Due file hanno lo stesso nome `zork1.dat`: per questo l'estrazione sceglie il file per **percorso completo**.

L'archivio non contiene manuale, mappa né *feelies* (gli oggetti allegati alla confezione originale). Le immagini della pagina di Internet Archive (copertina, schermate) non si usano: non sono libere.

## 2. Il file della storia in dettaglio

Valori letti dall'header (indirizzi in esadecimale):

| Campo | Valore | Note |
| --- | --- | --- |
| Versione | 3 | Come previsto per Zork I |
| Release / serial | 88 / 840726 | Identificano la versione |
| Inizio memoria alta | `4e37` | Da qui iniziano le routine |
| PC iniziale | `4f05` | Prima istruzione eseguita |
| Dizionario | `3b21` | 697 parole, voci da 7 byte, separatori `,` `.` `"` |
| Tabella oggetti | `02b0` | Circa 250 oggetti (massimo v3: 255) |
| Variabili globali | `2271` | |
| Memoria statica | `2e53` | La memoria dinamica è di 11.859 byte: gli snapshot per l'undo saranno piccoli |
| Abbreviazioni | `01f0` | 96 voci |
| Lunghezza dichiarata | 84.876 byte | Il file è lungo 92.160 byte |
| Checksum | `a129` | Verificato |

**Attenzione**: il file è più lungo di quanto dichiara l'header (7.284 byte di riempimento finale, dovuti ai settori del disco originale). Checksum ed estrazione devono usare la **lunghezza dell'header**, non quella del file.

## 3. Cosa servirà per leggere il file della storia

Ogni parte del file si legge seguendo *The Z-Machine Standards Document* 1.1, la specifica pubblica di riferimento.

| Cosa leggere | Sezione della specifica | Fase |
| --- | --- | --- |
| Header: versione, release, serial, puntatori, lunghezza, checksum | §11 | 1 |
| Mappa della memoria: dinamica, statica, alta; indirizzi impacchettati | §1 | 1 |
| Testo: Z-string, alfabeti, ZSCII | §3 | 2 |
| Abbreviazioni | §3.3 | 2 |
| Albero degli oggetti, attributi, proprietà (formato v3) | §12 | 3 |
| Dizionario e separatori | §13 | 3 |
| Formato delle istruzioni e degli operandi | §4 | 4 |
| Elenco delle istruzioni v3 | §14 e §15 | 4 e 8 |
| Formato dei salvataggi Quetzal | Documento Quetzal 1.4 | 8 |

## 4. Cosa servirà per leggere l'archivio

Due operazioni, entrambe con la libreria standard Java, già presente su Android e su PC, senza librerie esterne:

- **Impronta SHA-256** di zip e storia: `java.security.MessageDigest`.
- **Lettura dello zip**: `java.util.zip.ZipInputStream`, leggendo solo la voce `zork1/data/zork1.dat`.

Domanda aperta: dove mettere questo codice, perché `commonMain` non vede le classi Java.

| Opzione | Come funziona | Pro e contro |
| --- | --- | --- |
| A. Due piccole funzioni `expect`/`actual` in `:content-pack` | La stessa decina di righe in `jvmMain` e `androidMain` | Semplice, nessuna libreria; un piccolo doppione |
| B. Libreria Okio | Okio ha SHA-256 e lettura zip in Kotlin Multiplatform | Niente doppioni, ma una dipendenza in più |
| C. Solo nell'estrattore e nell'app | Ognuno verifica per conto suo | Nessun codice condiviso, ma la logica di verifica si sdoppia |

Raccomandazione: **A**, coerente con la regola "meccanismi standard quando bastano".

## 5. Cosa ci dice per il resto del progetto

- La v3 e la dimensione ridotta (meno di 100 KB) confermano che il perimetro iniziale è giusto.
- Le risorse grafiche e sonore **non** vengono dal gioco: andranno cercate nella fase 7, come previsto.
- Per manuale e mappa non c'è nulla di riusabile nell'archivio: se servono, si scrivono da zero o si prendono da fonti libere.
