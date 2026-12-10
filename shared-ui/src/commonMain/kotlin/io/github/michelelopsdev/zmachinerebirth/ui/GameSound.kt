package io.github.michelelopsdev.zmachinerebirth.ui

// I due campanellini dell'app (docs/33-suono-dei-comandi.md): li suona la piattaforma,
// l'interfaccia dice solo quale e quando.
enum class GameSound {
    // Si preme un pulsante o si invia un comando.
    COMMAND,

    // Il gioco ha finito di scrivere la risposta.
    ANSWER,
}

// Senza "Testo animato" la risposta compare subito: il suo campanellino aspetta che finisca quello del comando.
const val ANSWER_SOUND_DELAY_MILLIS = 250L
