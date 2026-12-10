package io.github.michelelopsdev.zmachinerebirth.desktop

import java.io.File

// I dati stanno nella cartella dell'utente e non accanto al programma:
// aggiornando la versione, partite e traduzioni restano.
fun dataFolder(): String {
    val os = System.getProperty("os.name").lowercase()
    val home = System.getProperty("user.home")
    val folder = when {
        os.contains("win") -> File(System.getenv("APPDATA") ?: home, "ZMachineRebirth")
        os.contains("mac") -> File(home, "Library/Application Support/ZMachineRebirth")
        else -> File(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "zmachine-rebirth")
    }
    folder.mkdirs()
    return folder.path
}
