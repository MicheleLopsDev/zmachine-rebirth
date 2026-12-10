package io.github.michelelopsdev.zmachinerebirth.extractor

import io.github.michelelopsdev.zmachinerebirth.contentpack.PACK_INFO_FILE
import io.github.michelelopsdev.zmachinerebirth.contentpack.PackInfo
import io.github.michelelopsdev.zmachinerebirth.contentpack.StringCatalog
import io.github.michelelopsdev.zmachinerebirth.contentpack.loadSupportedGames
import io.github.michelelopsdev.zmachinerebirth.contentpack.packInfoToJson
import io.github.michelelopsdev.zmachinerebirth.contentpack.stringsFileName
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Crea il pacchetto zip di una traduzione (docs/30-pacchetti-traduzione.md): pack.json, i testi,
// la licenza e il LEGGIMI. I due testi fissi stanno in resources/pack/.
fun buildPack(catalog: StringCatalog, stringsJson: String, version: Int, authors: List<String>, contact: String, output: File) {
    val title = loadSupportedGames().firstOrNull { it.id == catalog.game }?.title ?: catalog.game
    val info = PackInfo(
        game = catalog.game,
        release = catalog.release,
        serial = catalog.serial,
        language = catalog.language,
        version = version,
        title = "$title (${catalog.language})",
        authors = authors,
    )
    val readme = packText("LEGGIMI.txt")
        .replace("{title}", info.title)
        .replace("{release}", info.release.toString())
        .replace("{serial}", info.serial)
        .replace("{version}", info.version.toString())
        .replace("{authors}", authors.joinToString(", "))
        .replace("{contact}", contact)
    val files = linkedMapOf(
        PACK_INFO_FILE to packInfoToJson(info),
        stringsFileName(catalog.language) to stringsJson,
        "LEGGIMI.txt" to readme,
        "LICENSE.txt" to packText("LICENSE.txt").replace("{authors}", authors.joinToString(", ")),
    )
    output.absoluteFile.parentFile?.mkdirs()
    ZipOutputStream(output.outputStream()).use { zip ->
        for ((name, content) in files) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(content.encodeToByteArray())
            zip.closeEntry()
        }
    }
}

private fun packText(name: String): String =
    object {}.javaClass.getResource("/pack/$name")?.readText() ?: error("Manca la risorsa pack/$name")
