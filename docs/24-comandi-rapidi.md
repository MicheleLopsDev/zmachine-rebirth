# Comandi rapidi

*Analisi scritta e implementata il 10 dicembre 2026 su richiesta del maintainer: "un'icona + direttamente nella barra di scrittura che, cliccata, propone i comandi base più comuni come le direzioni, l'inventario ecc.; alle direzioni, dove al sud corrisponde S nella maniera classica, associare i caratteri delle frecce. Il bottone è solo un acceleratore grafico: invia comunque testo al prompt".*

È la miglioria 7 di [Migliorie per il giocatore](23-migliorie-per-il-giocatore.md), nella forma chiesta dal maintainer: non una riga fissa sopra la tastiera, ma un pannello che si apre con un pulsante "+" accanto al campo del comando.

## 1. Come funziona

- Nella barra di scrittura, a sinistra del campo, c'è un pulsante **+**. Toccandolo si apre un pannello sopra la barra; il pulsante diventa **×** e lo richiude.
- Ogni pulsante del pannello **scrive testo nel prompt**, come se lo si digitasse. Il gioco non sa che il comando arriva da un pulsante: stesso interprete, stessa traduzione dei comandi (`input_it.json`), stessa guida `aiuto`, stessa storia per "↑".
- Dopo un tocco il pannello si chiude, perché occupa molto schermo e nasconde la risposta del gioco (scelta del maintainer del 10 dicembre 2026, che sostituisce quella iniziale "resta aperto fino a ×"). Per più passi di seguito lo si riapre con **+**.

### Le direzioni

Una rosa dei venti 3×3 con la freccia e la lettera classica, più le direzioni verticali e dentro/fuori:

```
 ↖ NO    ↑ N    ↗ NE
 ← O    Guarda  → E
 ↙ SO    ↓ S    ↘ SE

 ⇑ Su   ⇓ Giù   Entra   Esci
```

- La freccia è solo sull'etichetta del pulsante. Nel prompt va la **parola intera** (`nord`, `sudovest`, `su`...), non la lettera né la freccia: le frecce non sono parole del gioco, e la lettera può essere ambigua. Per esempio in italiano `no` è sia "nordovest" sia la risposta "no", e infatti oggi `input_it.json` traduce `no` come risposta. Con `nordovest` non c'è dubbio.
- Le frecce non sono caratteri ASCII (l'ASCII ha solo `^`, `v`, `<`, `>`): sono i caratteri Unicode del blocco "Frecce" (U+2190-U+2199, U+21D1 e U+21D3).
- Al centro della rosa c'è **Guarda**: è il comando più usato dopo uno spostamento.

### I comandi

| Pulsante | Testo nel prompt | Tipo |
| --- | --- | --- |
| Inventario | `inventario` | Completo |
| Guarda | `guarda` | Completo |
| Aspetta | `aspetta` | Completo |
| Ancora | `ancora` (ripete l'ultimo comando) | Completo |
| Punteggio | `punteggio` | Completo |
| Esamina… | `esamina ` | Da completare con l'oggetto |
| Prendi… | `prendi ` | Da completare |
| Lascia… | `lascia ` | Da completare |
| Apri… | `apri ` | Da completare |
| Chiudi… | `chiudi ` | Da completare |
| Leggi… | `leggi ` | Da completare |
| Accendi… | `accendi ` | Da completare |
| Spegni… | `spegni ` | Da completare |
| Attacca… | `attacca ` | Da completare ("attacca troll con spada") |
| Salva | `salva` | Completo |
| Carica | `carica` | Completo |
| Aiuto | `aiuto` | Completo |

Tutte queste parole sono già in `input_it.json` (verificato): non serve toccare la traduzione. I puntini "…" sull'etichetta dicono che dopo bisogna scrivere l'oggetto.

Quando si gioca senza traduzione, il pannello è in inglese (`north`, `inventory`, `take `...), come la guida.

### Il carattere dei pulsanti

Non tutti i caratteri scelti per il testo hanno le frecce. Controllato con fontTools sui file inclusi:

| Carattere | ← ↑ → ↓ | ↖ ↗ ↘ ↙ |
| --- | --- | --- |
| JetBrains Mono, IBM Plex Mono, OpenDyslexic | Sì | Sì |
| Literata | Sì | No |
| Atkinson Hyperlegible Next | No | No |

Per questo i pulsanti del pannello usano il carattere dell'interfaccia (quello di sistema, che ha tutte le frecce), come gli altri pulsanti, e non il carattere del gioco. Così le frecce si vedono sempre uguali.

## 2. Scelte

Il maintainer non ha indicato preferenze sulle prime due righe: si sono seguite le raccomandazioni (B e pannello aperto fino a ×), facili da cambiare. Le classi le ha scritte tutte l'assistente.

| Domanda | Opzioni | Raccomandazione |
| --- | --- | --- |
| Cosa succede toccando un pulsante | A. scrive sempre nel campo, poi si preme Invia; B. i comandi completi (direzioni, inventario, guarda...) partono subito, quelli da completare (prendi, apri...) restano nel campo in attesa dell'oggetto; C. tutto parte subito | B: per muoversi basta un tocco, e il testo passa comunque dal prompt come scritto a mano (si vede nella partita con il ">") |
| Il pannello si chiude dopo un tocco | Sì; no, resta aperto fino a × | Sì (10 dicembre 2026): prima era no |
| Dove stanno le scelte dei pulsanti | In JSON (`quick-commands-it.json`, `quick-commands-en.json`); nel codice | JSON, per la regola sulle [risorse](13-formato-delle-risorse.md): chi traduce in un'altra lingua aggiunge un file |
| Salva e Carica nel pannello | Sì; no, si scrivono a mano | Sì: su telefono sono comandi che si dimenticano |

## 3. Formato del JSON

```json
{
  "directions": [
    { "label": "↖ NO", "text": "nordovest" },
    { "label": "↑ N", "text": "nord" },
    { "label": "↗ NE", "text": "nordest" },
    { "label": "← O", "text": "ovest" },
    { "label": "Guarda", "text": "guarda" },
    { "label": "→ E", "text": "est" },
    { "label": "↙ SO", "text": "sudovest" },
    { "label": "↓ S", "text": "sud" },
    { "label": "↘ SE", "text": "sudest" }
  ],
  "vertical": [
    { "label": "⇑ Su", "text": "su" },
    { "label": "⇓ Giù", "text": "giu" },
    { "label": "Entra", "text": "entra" },
    { "label": "Esci", "text": "esci" }
  ],
  "commands": [
    { "label": "Inventario", "text": "inventario" },
    { "label": "Prendi…", "text": "prendi ", "needsObject": true }
  ]
}
```

`needsObject` dice se il comando va completato (scelta B della sezione 2). La rosa dei venti è sempre di nove pulsanti, letti a gruppi di tre.

## 4. Lista di classi e risorse

| N. | Modulo | File | Cosa fa | Difficoltà |
| --- | --- | --- | --- | --- |
| 1 | `:shared-ui` | `resources/quick-commands-it.json`, `quick-commands-en.json` | Etichette e testi dei pulsanti, per lingua | Facile |
| 2 | `:shared-ui` | `QuickCommands.kt` | `@Serializable` del JSON e caricamento per lingua | Facile |
| 3 | `:shared-ui` | `QuickCommandsPanel.kt` | Il pannello: rosa dei venti 3×3, riga verticale, comandi in `FlowRow`; chiama `onCommand(testo, completo)` | Media |
| 4 | `:shared-ui` | `GameScreen.kt` | Pulsante +/× nella barra, pannello aperto o chiuso, invio subito o testo nel campo | Facile |
| 5 | Test | `QuickCommandsTest.kt` | I due JSON si leggono; la rosa ha nove pulsanti; ogni parola italiana dei pulsanti è conosciuta da `input_it.json` (così un pulsante non può mandare un comando che il gioco non capisce) | Facile |

`QuickCommands.kt` e il test sono Kotlin puro: adatti da scrivere per esercitarsi.

## 5. Implementazione

- Il pulsante "+" è il primo della barra: "+", campo del comando, "↑", "Invia".
- Un comando da completare mette il testo nel campo con il cursore in fondo e apre la tastiera (`FocusRequester`).
- Un comando completo passa per la stessa funzione `send` del pulsante Invia: compare nella partita con il ">" ed entra nella storia di "↑".
- Una lingua senza il suo file usa `quick-commands-en.json`.
- `QuickCommandsTest` controlla che ogni parola dei pulsanti italiani sia in `input_it.json`, e che solo i comandi da completare finiscano con uno spazio.

### Ritocchi alla libreria

Chiesti dal maintainer insieme ai comandi rapidi:

- ogni gioco della libreria sta in una cornice sottile con il bordo del colore dei comandi (ruggine sul tema chiaro, azzurro sullo scuro); un gioco da reimportare ha il bordo grigio;
- il titolo "Z-Machine Rebirth" è in IBM Plex Mono grassetto: tra i cinque caratteri è quello che ricorda di più i terminali e i PC IBM su cui si giocava Zork.

## 6. Effetti sul resto

- Motore, traduzione e salvataggi non cambiano.
- Il campo del comando si accorcia di un pulsante: sul Razr in verticale c'è spazio per "+", campo, "↑" e "Invia".
- Il pannello toglie spazio al testo solo mentre è aperto; il testo scorre come prima.
