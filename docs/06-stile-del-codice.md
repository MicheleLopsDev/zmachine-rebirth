# Stile del codice

Il codice di Z-Machine Rebirth deve servire da **esempio per chi inizia a programmare in Kotlin**. Chi lo apre deve riuscire a seguirlo senza conoscere pattern avanzati.

## 1. Principi

- **Leggibile prima che furbo**: una soluzione semplice e un po' più lunga è meglio di una compatta e difficile da capire.
- **Poche astrazioni**: niente interfacce, classi base o livelli intermedi che non servono adesso. Si aggiungono solo quando c'è un secondo caso reale.
- **Prima lo standard, poi un framework collaudato, mai la ruota reinventata**: si usano la libreria standard di Kotlin e i meccanismi standard (per esempio `Properties`) quando bastano. Se non bastano, si preferisce un framework consolidato, non nuovissimo, testato e con una buona documentazione (per esempio kotlinx.serialization per il JSON) al codice scritto a mano. Il codice scritto a mano si sceglie solo se il framework ha prestazioni pessime.
- **Versioni stabili e collaudate**, non per forza le ultime.
- **Nessuna dependency injection con framework**: gli oggetti si creano e si passano a mano.
- **Funzioni brevi con nomi che dicono cosa fanno**: `readHeader`, `decodeZString`, `findCurrentRoom`.
- **Nomi per esteso**: `objectNumber` e non `objNum`; le abbreviazioni solo se sono quelle della specifica Z-Machine.
- **Costrutti Kotlin di base**: `data class`, `when`, funzioni di estensione solo se rendono il codice più chiaro. Coroutine e Flow solo dove servono davvero (per esempio nella UI).

## 2. Commenti

**Pochi commenti, solo dove servono davvero.** Il primo strumento per spiegare il codice sono i nomi chiari. Un commento si scrive solo quando:

- spiega un **perché** che il codice da solo non può dire;
- segnala qualcosa che **merita attenzione**: un caso limite, una stranezza dei giochi Infocom, un punto in cui è facile sbagliare;
- rimanda alla sezione della specifica Z-Machine quando il comportamento non è intuitivo (per esempio "Standard 1.1, §3.2").

Quando c'è, il commento descrive il perché o il comportamento, non ripete come è scritto il codice.

| Da evitare | Da preferire |
| --- | --- |
| Incrementa il contatore di 2 | Le istruzioni Z-Machine sono lunghe almeno 2 byte, quindi saltiamo al successivo |
| Legge il byte all'indirizzo 0x00 | Nessun commento: il nome `readVersion` basta |
| Ciclo sugli oggetti | In v3 le stanze sono i figli dell'oggetto "Rooms": è una convenzione Infocom, non della specifica |

Se una funzione ha bisogno di un commento lungo per essere capita, conviene prima provare a rinominarla o dividerla.

## 3. Test

- I test sono anch'essi un esempio: nomi leggibili che descrivono il comportamento (`header di Zork I restituisce versione 3`).
- Un test verifica un solo comportamento.
- I file di gioco non si mettono tra le risorse di test: i test che li richiedono leggono il percorso da una proprietà locale e vengono saltati se il file manca.

## 4. Revisione

Ogni parte scritta dal maintainer o dall'assistente viene revisionata con queste domande:

1. Un principiante capirebbe cosa fa leggendo nomi e commenti?
2. C'è un'astrazione che si può togliere?
3. I commenti sono pochi, utili e spiegano il perché? Ce n'è qualcuno da togliere?
4. C'è un test per ogni caso limite della traccia?
