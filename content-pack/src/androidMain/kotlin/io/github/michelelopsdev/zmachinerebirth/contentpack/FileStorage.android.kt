package io.github.michelelopsdev.zmachinerebirth.contentpack

import java.io.File

actual fun readFile(path: String): ByteArray? {
    val file = File(path)
    return if (file.isFile) file.readBytes() else null
}

actual fun writeFile(path: String, content: ByteArray) {
    val target = File(path)
    target.parentFile?.mkdirs()
    val temporary = File("$path.tmp")
    temporary.writeBytes(content)
    // Su Windows renameTo fallisce se il file di destinazione esiste già: va cancellato prima.
    // java.nio.file.Files.move farebbe tutto in un colpo, ma su Android esiste solo dalla API 26.
    if (!temporary.renameTo(target)) {
        target.delete()
        check(temporary.renameTo(target)) { "Impossibile scrivere $path" }
    }
}

actual fun fileExists(path: String): Boolean = File(path).isFile

actual fun listFolders(path: String): List<String> =
    File(path).listFiles()?.filter { it.isDirectory }?.map { it.name } ?: emptyList()

actual fun deleteFolder(path: String) {
    File(path).deleteRecursively()
}
