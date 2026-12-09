package io.github.michelelopsdev.zmachinerebirth.contentpack

// Le operazioni sui file che servono alla libreria. I percorsi usano "/" anche su Windows.

// Restituisce null se il file non esiste.
expect fun readFile(path: String): ByteArray?

// Crea le cartelle mancanti. Scrive prima su un file temporaneo e poi lo rinomina,
// così un'interruzione a metà non lascia mai un file incompleto al posto di quello buono.
expect fun writeFile(path: String, content: ByteArray)

expect fun fileExists(path: String): Boolean

// I nomi delle sottocartelle; vuoto se la cartella non esiste.
expect fun listFolders(path: String): List<String>

expect fun deleteFolder(path: String)

expect fun deleteFile(path: String)

// Le impostazioni sono coppie chiave-valore in un file Properties (docs/13-formato-delle-risorse.md).
expect fun readSettings(path: String): Map<String, String>

expect fun writeSettings(path: String, settings: Map<String, String>)
