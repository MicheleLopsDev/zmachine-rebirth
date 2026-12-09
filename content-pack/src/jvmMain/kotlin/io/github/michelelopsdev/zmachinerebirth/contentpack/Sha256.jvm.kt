package io.github.michelelopsdev.zmachinerebirth.contentpack

import java.security.MessageDigest

actual fun sha256Hex(data: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(data)
    return digest.joinToString("") { byte -> "%02x".format(byte) }
}
