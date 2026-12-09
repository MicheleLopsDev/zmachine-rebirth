package io.github.michelelopsdev.zmachinerebirth.contentpack

// Una versione precisa di un gioco: solo con questa gli indirizzi dei pacchetti di traduzione combaciano.
data class SupportedGame(
    val id: String,
    val title: String,
    val archiveSha256: String,
    val storyPathInArchive: String,
    val storySha256: String,
    val version: Int,
    val release: Int,
    val serial: String,
    val checksum: Int,
)

// Valori presi da docs/09-giochi-supportati.md: se cambiano qui, vanno aggiornati anche lì.
val supportedGames = listOf(
    SupportedGame(
        id = "zork1",
        title = "Zork I: The Great Underground Empire",
        archiveSha256 = "709d7c0e302425d581f98cd4a664cb505921d4f6fa4f326c646024b5bc0f9409",
        storyPathInArchive = "zork1/data/zork1.dat",
        storySha256 = "0ae5ac229e79094ff368b6669356444af0f35e21d862a1baaa546989085c15fd",
        version = 3,
        release = 88,
        serial = "840726",
        checksum = 0xA129,
    ),
)
