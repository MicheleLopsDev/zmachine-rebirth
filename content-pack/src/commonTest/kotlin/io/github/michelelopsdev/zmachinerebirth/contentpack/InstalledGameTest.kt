package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class InstalledGameTest {
    @Test
    fun `un gioco installato torna uguale dopo il passaggio in JSON`() {
        val game = InstalledGame("zork1", "Zork I", 88, "840726", "0ae5")
        val json = Json.encodeToString(game)
        assertEquals(game, Json.decodeFromString<InstalledGame>(json))
    }
}
