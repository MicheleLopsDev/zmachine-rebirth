# Avvio e importazione dei giochi

*Analisi, prima del codice.*

Nelle versioni compilate (APK Android ed eseguibile Windows) il controllo SHA-256 è **automatico**: l'utente non deve fare nulla. Fa parte di un processo di inizializzazione comune, scritto una volta sola in `:content-pack` e uguale sulle due piattaforme.

## 1. I due momenti del controllo

### Importazione (una volta per gioco)

1. L'utente sceglie lo zip, o il file della storia, con il selettore della sua piattaforma (Android: memoria interna o SD; Windows: file system).
2. Parte da sola la verifica descritta in [Giochi supportati](09-giochi-supportati.md#2-verifica-e-estrazione): SHA-256 dello zip, estrazione del solo file della storia, SHA-256 della storia, header.
3. **Se va bene**: il file della storia viene copiato nella **cartella privata dell'app**, insieme a un piccolo file `Properties` con gioco, release, serial e SHA-256. Il gioco compare nella libreria.
4. **Se fallisce**: non viene salvato nulla e l'app mostra un messaggio chiaro (per esempio "Questo archivio non corrisponde alla versione supportata di Zork I"), con un rimando alla pagina dei giochi supportati.

### Avvio dell'app (ogni volta)

1. L'app legge la libreria dalla sua cartella privata.
2. Per ogni gioco ricalcola lo SHA-256 del file della storia e lo confronta con quello registrato. Per un file di 92 KB è un'operazione di pochi millisecondi.
3. **Se va bene**: il gioco è disponibile.
4. **Se fallisce** (file danneggiato o modificato): il gioco viene segnato come "da reimportare". I salvataggi restano, perché sono file separati.

## 2. Perché copiare il file della storia

- Il file originale può sparire: la scheda SD si rimuove, un file viene spostato o cancellato.
- Su Android, rileggere ogni volta un file esterno richiede di conservare un permesso di accesso a quel file: più complicato e più fragile.
- La copia è piccola (meno di 100 KB per gioco) e resta privata dell'app.
- Lo zip originale non viene copiato: dopo l'importazione non serve più.

## 3. Dove sta il codice

| Parte | Dove | Piattaforma |
| --- | --- | --- |
| Selettore del file | `:shared-ui` con `expect`/`actual` | Specifica: Storage Access Framework su Android, finestra di selezione su Windows |
| Verifica, estrazione, copia, registrazione nella libreria | `:content-pack`, `commonMain` | Comune |
| Controllo all'avvio | `:content-pack`, `commonMain`, chiamato dall'inizializzazione dell'app | Comune |
| Percorso della cartella privata | `expect`/`actual` | Android: cartella interna dell'app; Windows: cartella dati dell'utente |

## 4. Scelte aperte

| Scelta | Opzioni | Raccomandazione |
| --- | --- | --- |
| Quando ricontrollare | A ogni avvio; solo all'importazione | A ogni avvio: costa pochi millisecondi e scopre subito un file danneggiato |
| Dove tenere il gioco importato | Copia nella cartella privata dell'app; nessuna copia, si rilegge ogni volta il file dell'utente | Copia nella cartella privata |
