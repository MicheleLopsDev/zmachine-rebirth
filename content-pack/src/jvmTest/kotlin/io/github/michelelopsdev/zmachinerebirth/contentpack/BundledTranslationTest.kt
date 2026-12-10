package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class BundledTranslationTest {
    private fun installed(game: SupportedGame, release: Int = game.release) =
        InstalledGame(game.id, game.title, release, game.serial, game.storySha256)

    @Test
    fun `ogni gioco supportato ha la sua traduzione italiana dentro l'app`() {
        for (game in loadSupportedGames()) {
            val catalog = assertNotNull(readBundledTranslation(installed(game), "it"), game.id)
            assertEquals("it", catalog.language)
            // Senza i file delle risorse la traduzione non avrebbe articoli e comandi italiani.
            val translation = loadTranslation(catalog)
            assert(translation.genders.isNotEmpty()) { game.id }
        }
    }

    @Test
    fun `la traduzione dentro l'app non vale per un'altra versione del gioco`() {
        val zorkOne = loadSupportedGames().single { it.id == "zork1" }
        assertNull(readBundledTranslation(installed(zorkOne, release = 1), "it"))
        assertNull(readBundledTranslation(installed(zorkOne), "xx"))
    }
}
