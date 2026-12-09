# Giochi supportati

*Aggiornato al 9 dicembre 2026.*

Per ogni gioco il progetto supporta **una versione precisa**, riconosciuta dalle impronte SHA-256. Il controllo serve a una cosa sola: garantire che estrazione, traduzione e gioco funzionino, perché i pacchetti di traduzione combaciano solo con gli indirizzi di quella versione.

> **Esclusione di responsabilità.** Il progetto non distribuisce file di gioco e non si assume alcuna responsabilità sui file che l'utente si procura, né sulla loro provenienza, liceità o sicurezza. Il controllo SHA-256 verifica solo che il file sia identico alla versione supportata: non è una garanzia legale né un controllo antivirus.

## 1. Versioni supportate

### Zork I: The Great Underground Empire

| Voce | Valore |
| --- | --- |
| Fonte | Internet Archive, elemento `msdos_Zork_I_-_The_Great_Underground_Empire_1980` |
| Archivio da scaricare | `Zork_I_-_The_Great_Underground_Empire_1980.zip` |
| Dimensione dell'archivio | 158.448 byte |
| SHA-256 dell'archivio | `709d7c0e302425d581f98cd4a664cb505921d4f6fa4f326c646024b5bc0f9409` |
| File della storia nell'archivio | `zork1/data/zork1.dat` |
| Dimensione del file della storia | 92.160 byte |
| SHA-256 del file della storia | `0ae5ac229e79094ff368b6669356444af0f35e21d862a1baaa546989085c15fd` |
| Versione Z-Machine | 3 |
| Release | 88 |
| Serial | 840726 |
| Checksum dell'header | `a129` (verificato) |

Nell'archivio c'è anche `zork1/save/zork1.dat`, che **non** è il file della storia: per questo il file va scelto per percorso completo, non per nome.

### Zork II e Zork III

Da definire, con lo stesso procedimento.

## 2. Verifica e estrazione

Il controllo è codice comune (`:content-pack`), identico su Android e PC, e lo usano sia l'estrattore sia l'app. Avviene sempre in quest'ordine:

1. **Impronta dell'archivio**: si calcola lo SHA-256 dello zip e lo si confronta con la tabella. Se combacia, l'archivio è identico a quello di riferimento.
2. **Estrazione mirata**: dallo zip si legge **solo** il file della storia, al percorso indicato. Nessun altro file viene estratto o eseguito.
3. **Impronta della storia**: si calcola lo SHA-256 del file estratto e lo si confronta con la tabella.
4. **Controllo dell'header**: versione, release, serial e checksum devono coincidere.
5. Se uno dei controlli fallisce, il file viene rifiutato con un messaggio chiaro, per esempio "questo archivio non è la versione supportata".

Nelle versioni compilate questa verifica è automatica e bloccante all'importazione di ogni gioco: vedi [Avvio e importazione dei giochi](11-avvio-e-importazione.md).

Si accetta anche il **file della storia già estratto** (per esempio da un'altra copia identica): in quel caso si saltano i passi 1 e 2 e vale il passo 3.

### Sicurezza

- L'archivio contiene anche programmi DOS (`frotz.exe`, `CWSDPMI.EXE`, `_zork1.com`, `nnansi.com`). Il progetto **non li estrae e non li esegue mai**.
- L'impronta SHA-256 dice solo che il file è identico a quello di riferimento. Non è un antivirus. Il rischio si riduce perché si legge solo il file della storia, che è un insieme di dati per la Z-Machine e non un programma eseguibile dal sistema.

## 3. Dove mettere i file in locale

Vedi [Tool di estrazione](04-tool-di-estrazione.md#dove-mettere-i-file-di-gioco): lo zip va in `games/zork1/originale/`, il file della storia estratto in `games/zork1/story/`.

## 4. Regole

- Nei documenti e nel README si cita la versione **per nome**, senza link diretti ai file.
- Le impronte e i dati dell'header si possono pubblicare: sono numeri che identificano il file, non il suo contenuto.
- Il contenuto del file della storia (testo del gioco) non va mai nel repository.
