package io.github.michelelopsdev.zmachinerebirth.extractor

import io.github.michelelopsdev.zmachinerebirth.contentpack.StringCatalog
import io.github.michelelopsdev.zmachinerebirth.contentpack.catalogToJson
import io.github.michelelopsdev.zmachinerebirth.contentpack.readTranslationPackage
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PackBuilderTest {
    @Test
    fun `il pacchetto creato si rilegge come traduzione valida`() {
        val folder = createTempDirectory("zmr-pack").toFile()
        try {
            val catalog = StringCatalog("zork1", 88, "840726", "a129", "it", emptyList())
            val json = catalogToJson(catalog)
            val output = folder.resolve("zork1-it-1.zip")
            buildPack(catalog, json, 1, listOf("Prova"), "prova@example.com", output)

            val zip = output.readBytes()
            assertEquals(json, assertNotNull(readTranslationPackage(zip)).decodeToString())
            val names = java.util.zip.ZipInputStream(zip.inputStream()).use { input ->
                generateSequence { input.nextEntry?.name }.toList()
            }
            assertEquals(listOf("pack.json", "strings_it.json", "LEGGIMI.txt", "LICENSE.txt"), names)
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test
    fun `il LEGGIMI dice che la traduzione è amatoriale e come chiederne la rimozione`() {
        val folder = createTempDirectory("zmr-pack").toFile()
        try {
            val catalog = StringCatalog("zork1", 88, "840726", "a129", "it", emptyList())
            val output = folder.resolve("p.zip")
            buildPack(catalog, catalogToJson(catalog), 1, listOf("Prova"), "prova@example.com", output)
            val readme = java.util.zip.ZipFile(output).use { zip -> zip.getInputStream(zip.getEntry("LEGGIMI.txt")).readBytes().decodeToString() }
            assertTrue("amatoriale" in readme)
            assertTrue("prova@example.com" in readme)
            assertTrue("release 88, serial 840726" in readme)
        } finally {
            folder.deleteRecursively()
        }
    }
}
