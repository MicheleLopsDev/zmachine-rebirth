package io.github.michelelopsdev.zmachinerebirth.contentpack

// Legge una sola voce dello zip, cercata per percorso completo: lo zip di Zork I contiene due file
// "zork1.dat" (la storia e un salvataggio) e gli altri file, compresi i programmi DOS, non vengono mai estratti.
// Restituisce null se la voce non c'è.
expect fun readZipEntry(zip: ByteArray, entryPath: String): ByteArray?
