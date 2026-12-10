# Accordo degli aggettivi e scelta rapida degli oggetti

**Stato:** fatto nell'app (10 dicembre 2026). Le graffe sono nei fogli rivisti; i pacchetti di traduzione v2 vanno ancora pubblicati. "Preso/Presa" è rimandato.

Due richieste del maintainer dopo la prova sul Razr:

1. "La piccola cassetta postale è **chiuso**": l'aggettivo dopo il nome non si accorda. Succede in tutti e tre i giochi.
2. Toccando un comando del pannello **+** che vuole un oggetto, per esempio **Apri…**, l'app deve mostrare gli oggetti nominati sullo schermo, per sceglierne uno con un tocco.

## 1. Accordo degli aggettivi

### Perché succede

Il gioco costruisce la frase a pezzi: scrive "The ", poi il nome dell'oggetto, poi " is closed.". L'app accorda già l'articolo ("Il" diventa "La") perché lo vede subito prima del nome ([Il gioco tradotto](20-gioco-tradotto.md)). Il pezzo dopo il nome invece è un testo tradotto a sé, " è chiuso.", e non sa a quale oggetto si riferisce.

I testi interessati sono pochi: tra 35 e 48 per gioco, quasi tutti del tipo " è chiuso.", " ora è acceso.", " non è aperto.", " sembra confuso.".

### Soluzione proposta: le desinenze nel testo tradotto

Il traduttore scrive le quattro desinenze tra graffe, nell'ordine maschile, femminile, maschile plurale, femminile plurale:

```
" è chius{o|a|i|e}."
" ora è acces{o|a|i|e}."
```

Quando l'app scrive un testo con le graffe, sceglie la desinenza in base al genere dell'**ultimo oggetto scritto nella stessa frase**, cioè dall'ultimo a capo. Se nella frase non c'è nessun oggetto, usa la prima forma, il maschile singolare, come oggi.

| Pro | Contro |
| --- | --- |
| Il traduttore decide frase per frase; funziona per ogni lingua con generi | Le graffe vanno aggiunte ai testi tradotti, circa 40 per gioco |
| Codice piccolo e facile da testare, accanto all'accordo degli articoli | Le frasi senza oggetto scritto ("Preso.") restano al maschile |

Le graffe nei tre fogli le aggiungo io: trovo i testi con un controllo automatico, poi li rivedo uno per uno. Dopo serve la **versione 2 dei tre pacchetti** di traduzione, che correggerà anche il LEGGIMI.

### In più, se si vuole: "Preso." / "Presa."

Le risposte brevi come "Taken." non scrivono l'oggetto. Il parser di Zork però tiene in una variabile l'oggetto del comando (il complemento diretto). Usandola come riserva, quando nella frase non c'è un oggetto scritto, anche "Pres{o|a|i|e}." si accorderebbe con la cosa presa. Bisogna trovare il numero di quella variabile in ognuno dei tre giochi, con il disassemblatore. Si può fare in un secondo momento.

## 2. Scelta rapida degli oggetti

### Cosa c'è già

Gli oggetti riconosciuti nel testo sono già colorati, e toccandone uno la sua parola va nel campo ("apri " diventa "apri cassetta"). I pulsanti con i puntini ("Apri…") mettono il verbo nel campo e aprono la tastiera.

### Soluzione proposta

Dopo un pulsante con i puntini, sopra il campo compare una riga di pulsanti con gli **oggetti nominati nelle ultime risposte del gioco**: i più recenti per primi, senza doppioni, al massimo 12. Un tocco completa il comando e lo invia subito ("apri cassetta"). La tastiera resta chiusa, ma il campo si può sempre toccare per scrivere.

| Scelta | Proposta | Alternativa |
| --- | --- | --- |
| Quali oggetti | Quelli colorati nelle ultime 3 risposte del gioco: è "quello che si vede a schermo" | Quelli nella stanza e nell'inventario, letti dall'albero degli oggetti: più completi, ma comprendono anche oggetti nascosti o di scena, e il gioco usa attributi diversi per ogni titolo |
| Dopo il tocco | Il comando parte subito | Resta nel campo, da inviare con Invia |

### Un limite da sapere

La lista contiene solo gli oggetti che l'app riconosce e colora. In Zork II, per esempio, "lanterna in ottone" non è colorata, perché il nome tradotto dell'oggetto non coincide con quello usato nella descrizione. Correggere questi nomi rende più ricca anche la lista. Lo farei nella stessa revisione delle graffe.

## 3. Altro trovato durante l'analisi

In un testo di Zork III ("has died") il foglio rivisto ha un `\n` scritto come testo invece dell'a capo vero. Lo correggo insieme alle graffe.

## 4. Cosa è stato fatto

Scelte del maintainer: graffe sì, "Preso/Presa" dopo, oggetti dalle ultime 3 risposte con invio immediato.

- **Motore:** `Endings.kt` con `chooseEndings(testo, genere)`. `ZMachine` ricorda il genere dell'ultimo oggetto scritto (`sentenceGender`) e lo dimentica a ogni a capo. Le graffe con un numero di forme diverso da quattro restano come sono.
- **Fogli rivisti:** graffe aggiunte a 19 testi di Zork I, 22 di Zork II e 14 di Zork III. Anche il verbo si accorda nel numero (`{è|è|sono|sono}`), e i pronomi (`{lo|la|li|le} rifiuta`).
- **Correzioni:** in Zork II la lanterna della descrizione diventa "lampada in ottone", come il nome dell'oggetto; in Zork III l'a capo di "è morto" è vero.
- **Scelta rapida:** `recentObjects` in `TranscriptText.kt` prende fino a 12 oggetti dalle ultime 3 risposte, dal più recente. Toccando un comando con i puntini la riga compare sopra il campo e il pannello **+** si chiude; un tocco invia il comando. Senza oggetti si apre la tastiera come prima.
- **Prova sul Razr:** "La piccola cassetta postale è chiusa."; **Apri…** mostra "piccola cassetta postale" e "porta", e il tocco invia "apri cassetta".

Gli altri nomi che non coincidono con le descrizioni (una ventina, soprattutto stanze e pochi oggetti) restano da sistemare in una revisione successiva.
