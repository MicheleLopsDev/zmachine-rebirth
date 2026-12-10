package io.github.michelelopsdev.zmachinerebirth.contentpack

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val TIMEOUT_MILLIS = 15_000

actual fun downloadFile(url: String): ByteArray? {
    // Solo https: i pacchetti vengono da GitHub.
    if (!url.startsWith("https://")) return null
    return try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val bytes = connection.inputStream.use { it.readNBytesCompat(MAX_DOWNLOAD_SIZE + 1) }
            if (bytes.size > MAX_DOWNLOAD_SIZE) null else bytes
        } finally {
            connection.disconnect()
        }
    } catch (exception: IOException) {
        null
    }
}

// readNBytes esiste solo da Android 13: qui si legge a pezzi, fermandosi al limite.
private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
    val output = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (output.size() < limit) {
        val count = read(buffer)
        if (count < 0) break
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}
