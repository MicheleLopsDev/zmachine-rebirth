# Suono dei comandi

**Stato:** analisi, in attesa delle scelte del maintainer (10 dicembre 2026).

Richiesta del maintainer: un piccolo suono, "tipo campanellino magico", quando si preme un comando. Deve essere una cosa semplice che dia l'idea di magia.

## Da dove prendere il suono

1. **Generato da noi (proposta).** Un programmino nel progetto (`tools-extractor`) scrive un file WAV di circa mezzo secondo: tre note acute che salgono, con un'eco breve che si spegne. È opera nostra, quindi è sotto la licenza dell'app e non servono note su autori. Il file sta nelle risorse (`sounds/command.wav`, una ventina di KB), e chi vuole può rigenerarlo o cambiarlo.
2. **Da un archivio libero.** Per esempio i pacchetti audio di Kenney, che sono CC0. Così il suono è già fatto bene, ma bisogna scegliere il file e citare la fonte nelle Informazioni.

## Quando suona

1. **Ogni comando inviato (proposta):** pulsanti del pannello **+**, oggetti della scelta rapida, **Invia** e il tasto invio della tastiera.
2. **Solo i pulsanti** del pannello **+** e della scelta rapida. Chi scrive a mano non sente nulla.

## Acceso o spento

Proposta: un interruttore **Suoni** nelle Impostazioni, acceso all'inizio. Il volume è quello dei media del telefono. Con il telefono in silenzioso il suono si sente comunque, a meno che non si abbassi il volume dei media: se serve, si può aggiungere dopo il controllo della modalità silenziosa.

## Come funziona nel codice

- `shared-ui`: `expect fun playCommandSound()`, chiamata da `send` quando l'impostazione è accesa.
- Android: `SoundPool` carica il file una volta sola e lo suona senza ritardi.
- PC: per ora non fa nulla; la versione PC lo userà con `javax.sound`.
