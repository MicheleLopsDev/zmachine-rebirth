package io.github.michelelopsdev.zmachinerebirth.contentpack

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class FileStorageTest {
    private val folder = createTempDirectory("zmr-test").toFile()

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    @Test
    fun `scrive e rilegge un file creando le cartelle`() {
        val path = "${folder.path}/a/b/file.dat"
        writeFile(path, byteArrayOf(1, 2, 3))
        assertEquals(listOf<Byte>(1, 2, 3), readFile(path)?.toList())
    }

    @Test
    fun `sovrascrive un file esistente senza lasciare il temporaneo`() {
        val path = "${folder.path}/file.dat"
        writeFile(path, byteArrayOf(1))
        writeFile(path, byteArrayOf(2))
        assertEquals(listOf<Byte>(2), readFile(path)?.toList())
        assertFalse(File("$path.tmp").exists())
    }

    @Test
    fun `un file che non esiste restituisce null`() {
        assertNull(readFile("${folder.path}/manca.dat"))
    }

    @Test
    fun `una cartella che non esiste non ha sottocartelle`() {
        assertEquals(emptyList(), listFolders("${folder.path}/manca"))
    }
}
