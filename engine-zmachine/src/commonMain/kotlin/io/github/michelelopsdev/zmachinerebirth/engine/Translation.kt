package io.github.michelelopsdev.zmachinerebirth.engine

// Una traduzione pronta per l'interprete (docs/20-gioco-tradotto.md).
// I testi sono legati al loro indirizzo nella storia: quelli che mancano restano in inglese.
class Translation(
    val language: String,
    val texts: Map<Int, String>,
    // Gli oggetti senza genere sono maschili singolari.
    val genders: Map<Int, Gender>,
    val commands: CommandMap,
)

enum class Gender { MALE, FEMALE, MALE_PLURAL, FEMALE_PLURAL }
