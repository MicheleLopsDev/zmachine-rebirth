package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TranslationIndexTest {
    private val folder = createTempDirectory("zmr-index").toFile()
    private val library = GameLibrary(folder.path)
    private val zorkOne = InstalledGame("zork1", "Zork I", 88, "840726", "")
    private fun pack(release: Int = 88, sha256: String = "00") =
        AvailablePack("zork1", release, "840726", "it", "Italiano", 1, "https://example.com/zork1-it-1.zip", sha256)

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `l'indice si rilegge uguale`() {
        val index = TranslationIndex(listOf(pack()))
        assertEquals(index, parseTranslationIndex(translationIndexToJson(index)))
    }

    @Test
    fun `un indice rovinato non ha pacchetti`() {
        assertTrue(parseTranslationIndex("non è json").packs.isEmpty())
    }

    @Test
    fun `si mostrano solo i pacchetti per la versione installata`() {
        val index = TranslationIndex(listOf(pack(), pack(release = 1)))
        assertEquals(listOf(zorkOne to pack()), packsFor(index, listOf(zorkOne)))
    }

    @Test
    fun `un file con un'impronta diversa da quella dell'indice non si installa`() {
        assertNull(library.installDownloadedPack(pack(sha256 = "ab"), byteArrayOf(1, 2, 3)))
    }

    @Test
    fun `l'indirizzo dell'indice è https`() {
        assertTrue(loadTranslationSource().indexUrl.startsWith("https://"))
    }
}
