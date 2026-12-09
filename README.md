# Z-Machine Rebirth

Interprete Z-Machine open source in Kotlin, pensato per riportare in vita le grandi avventure testuali degli anni '80 su Android, e in seguito su PC, con un'interfaccia moderna e la traduzione in più lingue.

> **Stato del progetto:** fase 0, struttura del progetto. La logica di gioco non è ancora iniziata.
> A che punto siamo: [Stato del progetto](docs/00-stato.md). La documentazione completa è nella cartella [`docs/`](docs/README.md).

---

## Cos'è

Z-Machine Rebirth è un interprete *clean-room* della Z-Machine, la macchina virtuale usata da Infocom per le sue avventure testuali. Esegue i file di gioco originali (`.z3`) e li presenta in modo moderno:

- **lettura in stile librogame**, con paragrafi narrativi ben separati e uno storico consultabile;
- **comandi senza tastiera**: pad a frecce per muoversi e barra di verbi con icone per agire sugli oggetti;
- **input testuale opzionale** per chi preferisce scrivere i comandi;
- **traduzione in più lingue**, a partire dall'italiano, tramite pacchetti esterni;
- **automap** delle stanze visitate con note personali;
- **undo** di più mosse e salvataggi a slot;
- **illustrazioni e audio facoltativi** da fonti libere (CC0 o pubblico dominio).

Si può giocare in due modalità: **classica**, fedele all'originale con il minimo di aiuti, oppure **migliorata**, con tutte le novità elencate sopra. Dettagli in [Modalità di gioco](docs/08-modalita-di-gioco.md).

I primi giochi supportati sono **Zork I, II e III** (Z-Machine versione 3).

## Cosa NON contiene

Questo progetto **non include nessun file di gioco**. Contiene solo l'interprete, gli strumenti e i pacchetti di traduzione.

Per giocare devi procurarti il file originale e caricarlo nell'app: vedi [Dove trovare i giochi originali](#dove-trovare-i-giochi-originali).

"Zork" è un marchio dei rispettivi proprietari. Z-Machine Rebirth è un progetto indipendente, non affiliato né approvato da loro. Dettagli in [Licenze e marchi](docs/05-licenze-e-marchi.md).

## Dove trovare i giochi originali

Z-Machine Rebirth non include file di gioco: devi procurarti tu il file della storia (il cosiddetto *story file*, con estensione `.z3`, oppure `.DAT` nelle vecchie versioni per DOS). Le strade possibili sono queste, in ordine di sicurezza legale.

### 1. Comprare la versione commerciale (consigliato)

*The Zork Anthology* (Zork I, II, III, Beyond Zork, Zork Zero, Planetfall) è in vendita su [GOG](https://www.gog.com/en/game/the_zork_anthology) e su [Steam](https://store.steampowered.com/app/570580). Contiene le versioni originali per DOS: dentro la cartella di ogni gioco c'è il file della storia da caricare nell'app.

### 2. Compilare il sorgente libero

Microsoft ha rilasciato nel 2025 il codice sorgente di Zork I, II e III sotto licenza MIT, nei repository [historicalsource/zork1](https://github.com/historicalsource/zork1), [zork2](https://github.com/historicalsource/zork2) e [zork3](https://github.com/historicalsource/zork3). Puoi compilarlo con [ZILF](https://www.ifwiki.org/ZILF) e ottenere un file `.z3` del tutto libero.

Attenzione: sono versioni di sviluppo finali, non identiche a quelle vendute all'epoca. I pacchetti di traduzione sono legati a una release precisa, quindi controlla quali release supporta ogni pacchetto.

### 3. Internet Archive

Su Internet Archive si trovano copie delle versioni originali, scaricabili gratuitamente. Ricorda però che "scaricabile gratis" non vuol dire "libero": le release commerciali non sono coperte dalla licenza MIT e restano dei rispettivi proprietari. Verificare di poterle usare è responsabilità di chi le scarica. Per questo il progetto non mette link diretti a quei file e l'app non li scarica.

### Versioni compatibili

L'app riconosce il file dalla sua impronta SHA-256 e dall'header (release, serial, checksum). Al momento è supportata:

| Gioco | Versione | Release / serial |
| --- | --- | --- |
| Zork I | Elemento Internet Archive `msdos_Zork_I_-_The_Great_Underground_Empire_1980`, archivio `Zork_I_-_The_Great_Underground_Empire_1980.zip` | 88 / 840726 |

L'app accetta lo zip così com'è: lo verifica e ne legge solo il file della storia, senza estrarre né eseguire i programmi DOS che contiene. Impronte e dettagli sono in [Giochi supportati](docs/09-giochi-supportati.md).

> **Esclusione di responsabilità.** Z-Machine Rebirth non distribuisce file di gioco e non si assume alcuna responsabilità sui file che ti procuri, né sulla loro provenienza, liceità o sicurezza. Il controllo SHA-256 serve solo a garantire che le operazioni del progetto (estrazione, traduzione, gioco) funzionino con la versione supportata: non è una garanzia legale né un controllo antivirus.

## Piattaforme

| Piattaforma | Stato |
| --- | --- |
| Android | Primo obiettivo, gratis sul Google Play Store |
| PC (Windows, macOS, Linux) | Previsto dopo Android, gratis su itch.io |

## Tecnologie

- **Kotlin Multiplatform**, con motore e logica condivisi in `commonMain`
- **Compose Multiplatform** per l'interfaccia
- **Gradle Kotlin DSL** e *version catalog* (`gradle/libs.versions.toml`)
- Progetto pensato per **Android Studio**: si apre, si compila e si esegue da lì senza passaggi esterni
- **Codice semplice e massima compatibilità**: versioni stabili e collaudate invece delle più recenti, poche dipendenze, meccanismi standard quando bastano (per esempio `Properties` per le impostazioni), per girare sul maggior numero possibile di dispositivi Android

## Struttura prevista

| Modulo | Ruolo |
| --- | --- |
| `:engine-zmachine` | Motore Z-Machine in Kotlin puro: memoria, Z-string, oggetti, dizionario, istruzioni, undo |
| `:content-pack` | Pacchetti di traduzione multilingua, icone, illustrazioni e audio |
| `:tools-extractor` | Strumento desktop che analizza un file di gioco e produce il catalogo per traduzione e mappa |
| `:shared-ui` | Interfaccia Compose Multiplatform condivisa |
| `:app` | Punto di ingresso Android |

Dettagli in [Architettura](docs/02-architettura.md).

## Aprire il progetto

1. Clona il repository.
2. In Android Studio scegli **File > Open** e seleziona la cartella del progetto.
3. Attendi la sincronizzazione di Gradle (serve JDK 17 o superiore; quello incluso in Android Studio va bene).
4. Esegui la configurazione `app` per installare l'app sul telefono o sull'emulatore.

## Documentazione

| Documento | Contenuto |
| --- | --- |
| [Stato del progetto](docs/00-stato.md) | A che punto siamo, prossimi passi, decisioni aperte |
| [Decisioni](docs/01-decisioni.md) | Le scelte già prese e quelle ancora aperte |
| [Architettura](docs/02-architettura.md) | Moduli, piattaforme, Android Studio, piano a fasi |
| [Traduzione multilingua](docs/03-traduzione-multilingua.md) | Come si traduce un gioco senza modificarlo |
| [Tool di estrazione](docs/04-tool-di-estrazione.md) | Come si analizza un file `.z3` |
| [Licenze e marchi](docs/05-licenze-e-marchi.md) | Cosa è libero, cosa no, e cosa ne consegue |
| [Stile del codice](docs/06-stile-del-codice.md) | Come scriviamo il codice e i commenti |
| [Distribuzione](docs/07-distribuzione.md) | Dove e come verrà pubblicato, gratis |
| [Modalità di gioco](docs/08-modalita-di-gioco.md) | Classica e migliorata |
| [Giochi supportati](docs/09-giochi-supportati.md) | Versioni supportate, impronte SHA-256, verifica |

## Contribuire

Il codice vuole essere **un esempio per chi inizia a programmare in Kotlin**: semplice da seguire, con poche astrazioni e pochi commenti, solo dove spiegano un perché o segnalano qualcosa che merita attenzione. Vedi [Stile del codice](docs/06-stile-del-codice.md).

Il progetto è nella fase di analisi. Le proposte sono benvenute tramite *issue*. Prima di proporre codice, leggi [Decisioni](docs/01-decisioni.md) e [Architettura](docs/02-architettura.md).

Il progetto è portato avanti da una sola persona, a costo zero: ogni risorsa (illustrazioni, icone, audio) deve essere gratuita e libera. Chi vuole contribuire con asset propri sotto licenza libera è il benvenuto.

Le traduzioni in nuove lingue saranno il modo più semplice per contribuire: aggiungere una lingua vorrà dire aggiungere una cartella di file, senza toccare il codice. Il comando `tools-extractor --strings` estrae già tutti i testi dal tuo file del gioco: vedi [Come aggiungere una lingua](docs/18-estrazione-testi.md#4-come-aggiungere-una-lingua).

## Licenza

GPLv3, come ScummVM. Vedi [Licenze e marchi](docs/05-licenze-e-marchi.md).

## Ringraziamenti

- Infocom, per aver creato la Z-Machine e i suoi giochi.
- Microsoft, per aver rilasciato nel 2025 il sorgente di Zork I-III sotto licenza MIT.
- Graham Nelson e la comunità dell'Interactive Fiction, per *The Z-Machine Standards Document*.
- Gli autori di ztools, ZDevtools e ZILF, usati come riferimento per i test.
