package io.github.michelelopsdev.zmachinerebirth.contentpack

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

// Il file originale non è nel repository: il percorso si indica in local.properties con "zmr.zork1.zip".
// Senza quella riga il test non controlla nulla e lo dice nel log.
class ZorkOneArchiveTest {
    @Test
    fun `lo zip originale di Zork I viene accettato`() {
        val path = System.getProperty("zmr.zork1.zip")
        if (path == null) {
            println("ZorkOneArchiveTest saltato: manca zmr.zork1.zip in local.properties")
            return
        }
        val result = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        assertEquals("zork1", result.game.id)
        assertEquals(88, result.header.release)
        assertEquals("840726", result.header.serial)
        assertEquals(0xA129, result.header.checksum)
    }
}
