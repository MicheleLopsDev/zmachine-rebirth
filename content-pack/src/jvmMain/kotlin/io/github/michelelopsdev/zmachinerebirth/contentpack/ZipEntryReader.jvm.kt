package io.github.michelelopsdev.zmachinerebirth.contentpack

import java.util.zip.ZipInputStream

actual fun readZipEntry(zip: ByteArray, entryPath: String): ByteArray? {
    ZipInputStream(zip.inputStream()).use { input ->
        var entry = input.nextEntry
        while (entry != null) {
            if (entry.name == entryPath) {
                return input.readBytes()
            }
            entry = input.nextEntry
        }
    }
    return null
}
