package io.github.michelelopsdev.zmachinerebirth.contentpack

data class LibraryEntry(val game: InstalledGame, val status: GameStatus)

enum class GameStatus {
    READY,

    // Il file della storia è sparito: il gioco va importato di nuovo, i salvataggi restano.
    NEEDS_REIMPORT,
}
