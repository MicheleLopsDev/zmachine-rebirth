# Suono dei comandi

**Stato:** fatto (10 dicembre 2026).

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

## Scelte del maintainer e cosa è stato fatto

Il maintainer ha chiesto **due** suoni generati dall'app, semplici campanellini "che fanno magia": uno quando si preme un pulsante o l'invio, uno quando il gioco ha finito di scrivere la risposta.

- `tools-extractor --sounds <cartella>` (`SoundMaker.kt`) genera `sound_command.wav` (tre note che salgono: Mi, Sol diesis, Si) e `sound_answer.wav` (due note morbide che scendono). Ogni nota è una sinusoide con due armoniche da campana (2,76 e 5,4 volte) che si spengono piano. Mono, 16 bit, 22.050 Hz, 34 e 48 KB.
- I file stanno in `app/src/main/res/raw/` e si rigenerano con il comando sopra.
- `GameSound` (COMMAND, ANSWER) in `shared-ui`; `App` riceve `playSound` dalla piattaforma. `GameScreen.send` suona il comando e, 250 millisecondi dopo, la risposta, che arriva subito.
- Android: `Sounds.kt` con `SoundPool`, uso "gioco", volume dei media.
- Impostazioni: **Suoni** sì/no, acceso all'inizio (chiave `sounds` in settings.properties).
- Provato sul Razr: i due suoni partono uno dopo l'altro a ogni comando.
