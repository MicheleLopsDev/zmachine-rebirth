package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.StoryHeader

sealed class ImportResult {
    // Non è una data class perché contiene un ByteArray, che non si confronta per contenuto.
    class Valid(val game: SupportedGame, val story: ByteArray, val header: StoryHeader) : ImportResult()

    data class Rejected(val reason: RejectReason) : ImportResult()
}

// Il messaggio per l'utente lo sceglie l'interfaccia, così può essere tradotto.
enum class RejectReason {
    UNKNOWN_ARCHIVE,
    MISSING_STORY,
    UNKNOWN_STORY,
    HEADER_MISMATCH,
}
