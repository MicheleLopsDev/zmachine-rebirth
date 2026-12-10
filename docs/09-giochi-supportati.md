# Giochi supportati

*Aggiornato al 10 dicembre 2026.*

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

### Zork II: The Wizard of Frobozz

| Voce | Valore |
| --- | --- |
| Fonte | Internet Archive, elemento `msdos_Zork_II_-_The_Wizard_of_Frobozz_1981` |
| Archivio da scaricare | `Zork_II_-_The_Wizard_of_Frobozz_1981.zip` |
| Dimensione dell'archivio | 167.011 byte |
| SHA-256 dell'archivio | `4148a860bc0e0caf87c988d0d621bfc5f467c44e40d6c437279285c7b5919563` |
| File della storia nell'archivio | `zork2/data/zork2.dat` |
| Dimensione del file della storia | 92.160 byte |
| SHA-256 del file della storia | `abf145d22371f825f13388587d92632bcde90582698f774b896b123a90e1fb1e` |
| Versione Z-Machine | 3 |
| Release | 48 |
| Serial | 840904 |
| Checksum dell'header | `d899` (verificato) |

Come in Zork I, `zork2/save/zork2.dat` è un salvataggio e non il file della storia.

### Zork III: The Dungeon Master

| Voce | Valore |
| --- | --- |
| Fonte | Internet Archive, elemento `msdos_Zork_III_-_The_Dungeon_Master_1982` |
| Archivio da scaricare | `Zork_III_-_The_Dungeon_Master_1982.zip` |
| Dimensione dell'archivio | 200.375 byte |
| SHA-256 dell'archivio | `54d75f695837075094d62cb20ce9811bf17c13c7b9be59f57a6552fa1116e427` |
| File della storia nell'archivio | `zork3/DATA/ZORK3.DAT` |
| Dimensione del file della storia | 92.160 byte |
| SHA-256 del file della storia | `dce7e6f757fb8379dea9da9c13cdda5412ba03fa9b70d79fb6b8c7faf5970692` |
| Versione Z-Machine | 3 |
| Release | 17 |
| Serial | 840727 |
| Checksum dell'header | `2e7a` (verificato) |

In questo archivio i nomi sono in maiuscolo e il file della storia c'è due volte, identico: `zork3/DATA/ZORK3.DAT` e `zork3/ZORK3.DAT`. Si usa il primo, per coerenza con gli altri due giochi.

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

- Gli archivi contengono anche programmi DOS (`frotz.exe`, `CWSDPMI.EXE`, `_zork1.com`, `_zork2.com`, `_ZORK3.COM`, `nnansi.com`). Il progetto **non li estrae e non li esegue mai**.
- L'impronta SHA-256 dice solo che il file è identico a quello di riferimento. Non è un antivirus. Il rischio si riduce perché si legge solo il file della storia, che è un insieme di dati per la Z-Machine e non un programma eseguibile dal sistema.

## 3. Dove mettere i file in locale

Vedi [Tool di estrazione](04-tool-di-estrazione.md#dove-mettere-i-file-di-gioco): lo zip va in `games/zorkN/originale/`, il file della storia estratto in `games/zorkN/story/` (`zork1.dat`, `zork2.dat`, `zork3.dat`).

## 4. Regole

- Nei documenti e nel README si cita la versione **per nome**, senza link diretti ai file.
- Le impronte e i dati dell'header si possono pubblicare: sono numeri che identificano il file, non il suo contenuto.
- Il contenuto del file della storia (testo del gioco) non va mai nel repository.
