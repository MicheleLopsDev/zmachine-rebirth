# Decisioni

Registro delle scelte di progetto. Ogni nuova decisione si aggiunge in cima alla tabella "Prese".

## Prese

| Data | Decisione | Motivo |
| --- | --- | --- |
| 2026-12-09 | Salvataggi in formato Quetzal, un solo spazio per gioco; salvataggio automatico dopo ogni comando; l'app riapre l'ultima partita in corso (vedi [Sessione 5](17-sessione-5-salvataggi.md)) | Standard compatibile con altri interpreti; la partita non si perde mai |
| 2026-12-09 | L'interprete v3 si anticipa rispetto all'estrattore completo, su richiesta del maintainer: prima del software che gira, poi disassemblatore, mappa e grammatica | Vedere il gioco funzionare presto e verificare il motore sul file reale |
| 2026-12-09 | Prima i componenti standard di Kotlin; poi un framework consolidato (non nuovissimo, testato, ben documentato) invece di codice scritto a mano, salvo prestazioni pessime (vedi [Stile del codice](06-stile-del-codice.md)) | Meno codice da mantenere e più affidabile |
| 2026-12-09 | Tutte le risorse in file JSON separati, uno per tipo di contenuto, letti con kotlinx.serialization; le impostazioni restano in `Properties` (vedi [Formato delle risorse](13-formato-delle-risorse.md)) | Dati separati dal codice, facili da correggere e tradurre |
| 2026-12-09 | Il controllo SHA-256 scatta in automatico solo all'importazione, per ogni gioco configurato, ed è bloccante: se fallisce il gioco non si installa. Il gioco importato si copia nella cartella privata dell'app | Semplice e sicuro; all'avvio nessun ricontrollo |
| 2026-12-09 | Nelle versioni compilate il controllo SHA-256 è automatico e comune ad Android e Windows | L'utente non deve fare nulla; stesso comportamento ovunque |
| 2026-12-09 | Verifica ed estrazione dei file di gioco in codice comune (`:content-pack`); solo la scelta del file è per piattaforma (Android: memoria interna o SD; Windows: file system) | Stesso comportamento su Android e PC |
| 2026-12-09 | Lettura di zip e SHA-256 con `expect`/`actual` in `:content-pack`, usando solo la libreria standard Java | Nessuna dipendenza esterna; il doppione tra Android e PC è di poche righe |
| 2026-12-09 | Zork I supportato: elemento Internet Archive `msdos_Zork_I_-_The_Great_Underground_Empire_1980` (release 88, serial 840726), citato per nome senza link | Versione scelta dal maintainer e facile da reperire |
| 2026-12-09 | Verifica con SHA-256 dello zip e del file della storia; si estrae solo il file della storia, mai i programmi DOS | Integrità del file e sicurezza |
| 2026-12-09 | Modalità implementate in una sola app: si sceglie a inizio partita e si può cambiare dalle impostazioni della partita | Un solo codice e un solo APK; la modalità si salva con la partita |
| 2026-12-09 | Due modalità di gioco: classica (fedele, minimo di aiuti) e migliorata (tutte le migliorie) | Rispettare chi vuole l'esperienza originale e offrire comodità a chi le preferisce |
| 2026-12-09 | Distribuzione gratuita: APK sul Play Store, versione PC su itch.io | Raggiungere più giocatori possibile senza costi per loro |
| 2026-12-09 | Risorse da archivi open source; generate con l'IA solo se non si trova nulla | Massima libertà di licenza a costo zero |
| 2026-12-09 | Dopo i tool e l'estrazione, una fase di sola analisi su quali risorse servono e come ottenerle, prima del codice del gioco | Decidere con i dati estratti, non a priori |
| 2026-12-09 | Budget zero oltre all'abbonamento già attivo, un solo sviluppatore | Progetto open source personale: niente artisti, servizi o librerie a pagamento |
| 2026-12-09 | Prima di ogni sessione di sviluppo l'assistente presenta la lista di classi e risorse da implementare; il maintainer sceglie quelle che vuole scrivere (con traccia e verifica), il resto lo fa l'assistente | La scelta si fa quando il lavoro è concreto, non in anticipo |
| 2026-12-09 | Un documento per ogni aspetto più un documento di stato aggiornato a ogni passo | Facile riprendere il lavoro, tornare indietro e verificare lo stato |
| 2026-12-09 | Il codice è un esempio per chi inizia con Kotlin: poche astrazioni, pochi commenti, solo sul perché o su ciò che merita attenzione (vedi [Stile del codice](06-stile-del-codice.md)) | Il progetto deve essere facile da seguire e da imparare |
| 2026-12-10 | Le traduzioni sono pacchetti zip amatoriali in un repository separato, scaricati dall'app tramite un indice e verificati con SHA-256, senza password; ogni LEGGIMI dice come chiederne la rimozione via email (vedi [Pacchetti di traduzione](30-pacchetti-traduzione.md)) | L'app resta senza testo del gioco; una traduzione si toglie senza toccare l'app; vale per tutti i giochi futuri |
| 2026-12-10 | (Superata dalla riga sopra) La traduzione italiana di Zork I, II e III è dentro l'app, con la nota MIT del sorgente di Zork (vedi [Traduzioni dentro l'app](29-traduzioni-nell-app.md)) | Il gioco importato è subito in italiano; i testi sono nel sorgente MIT. I file delle storie restano fuori |
| 2026-12-10 | Zork II (release 48) e Zork III (release 17) dagli zip DOS di Internet Archive della stessa serie di Zork I | Una release per gioco, procurata dal maintainer, come per Zork I |
| 2026-12-09 | Codice semplice, versioni stabili e collaudate, massima compatibilità Android; impostazioni con `Properties` invece di DataStore | Girare sul maggior numero di dispositivi con meno complessità |
| 2026-12-09 | Commit preparati dall'assistente, push fatte dal maintainer | Il maintainer controlla cosa arriva su GitHub |
| 2026-12-09 | Progetto pienamente compatibile con Android Studio | È l'ambiente di sviluppo del maintainer |
| 2026-12-09 | Si parte dai tool di estrazione, prima del motore completo | Servono per traduzione, mappa e scelta delle illustrazioni |
| 2026-12-09 | Il maintainer scrive alcune parti in Kotlin, con traccia e revisione | Allenamento nella scrittura Kotlin |
| 2026-12-09 | Kotlin Multiplatform da subito, inizialmente solo target Android | Il PC arriverà senza dover migrare UI e risorse |
| 2026-12-09 | Traduzioni multilingua, con una cartella per lingua | Aggiungere una lingua non deve richiedere codice |
| 2026-12-09 | Traduzione per indirizzo della stringa con modelli di frase | È deterministica e gestisce articoli, generi e accordi |
| 2026-12-09 | Il progetto non include file di gioco | L'utente carica l'originale che si è procurato |
| 2026-12-09 | Nome "Z-Machine Rebirth", senza "Zork" | Il marchio Zork non è libero |
| 2026-12-09 | Licenza GPLv3, come ScummVM | Copyleft coerente con i progetti di preservazione |

## Aperte

| Scelta | Opzioni | Raccomandazione |
| --- | --- | --- |
| Account Play Store (25 dollari una tantum) | Pagarlo; pubblicare solo su F-Droid, GitHub e itch.io | Da decidere: è l'unica spesa prevista oltre all'abbonamento |
| Pubblicazione anche su F-Droid | Sì; no | Sì, se le dipendenze restano tutte open source |
| Dove gira l'estrattore | Strumento desktop da Android Studio; schermata di debug nell'app; entrambi | Strumento desktop |
| Profondità dell'analisi del codice | Disassemblatore; decompilatore verso uno pseudo-ZIL | Disassemblatore |
| Allineamento con il sorgente MIT | Manuale; automatico per somiglianza | Manuale all'inizio, automatico dopo |
| Test di confronto | Confronto con txd e infodump; solo test scritti a mano | Entrambi |
| Lingua del README | Italiano; inglese; entrambi | Da decidere |
| Interfaccia librogame | Parser con impaginazione migliore; scelte guidate | Parser con impaginazione migliore |
