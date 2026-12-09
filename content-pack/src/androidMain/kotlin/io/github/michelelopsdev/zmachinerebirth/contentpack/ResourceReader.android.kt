package io.github.michelelopsdev.zmachinerebirth.contentpack

actual fun readResourceText(name: String): String {
    val stream = SupportedGame::class.java.getResourceAsStream("/$name")
        ?: error("Risorsa mancante: $name")
    return stream.use { it.readBytes().decodeToString() }
}
