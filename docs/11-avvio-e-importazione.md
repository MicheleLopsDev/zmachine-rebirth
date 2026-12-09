# Avvio e importazione dei giochi

*Analisi, prima del codice.*

Nelle versioni compilate (APK Android ed eseguibile Windows) il controllo SHA-256 è **automatico e bloccante**: parte da solo **solo quando si importa un gioco**, per ogni gioco che si configura, e se fallisce il gioco non viene installato. Fa parte di un processo comune, scritto una volta sola in `:content-pack` e uguale sulle due piattaforme.

## 1. Importazione di un gioco

1. L'utente sceglie lo zip, o il file della storia, con il selettore della sua piattaforma (Android: memoria interna o SD; Windows: file system).
2. Parte da sola la verifica descritta in [Giochi supportati](09-giochi-supportati.md#2-verifica-e-estrazione): SHA-256 dello zip, estrazione del solo file della storia, SHA-256 della storia, header.
3. **Il controllo è bloccante**: finché non è finito il gioco non è utilizzabile, e solo un esito positivo permette di installarlo.
4. **Se va bene**: il file della storia viene copiato nella **cartella privata dell'app**, insieme a un piccolo file `game.json` con gioco, release, serial e SHA-256 (vedi [Sessione 2](14-sessione-2-libreria.md)). Il gioco compare nella libreria.
5. **Se fallisce**: il gioco **non viene installato**, non viene salvato nulla e l'app mostra un messaggio chiaro (per esempio "Questo archivio non corrisponde alla versione supportata di Zork I"), con un rimando alla pagina dei giochi supportati.

## Avvio dell'app

All'avvio non si ricalcola lo SHA-256: l'app legge la libreria dalla sua cartella privata e considera validi i giochi già installati. Se il file della storia manca o non si legge, il gioco viene segnato come "da reimportare"; i salvataggi restano, perché sono file separati.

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
| Percorso della cartella privata | `expect`/`actual` | Android: cartella interna dell'app; Windows: cartella dati dell'utente |

## 4. Decisioni

- Controllo solo all'importazione, automatico per ogni gioco configurato e bloccante.
- Il gioco importato viene copiato nella cartella privata dell'app.
