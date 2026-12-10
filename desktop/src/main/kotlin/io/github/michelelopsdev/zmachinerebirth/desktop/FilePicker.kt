package io.github.michelelopsdev.zmachinerebirth.desktop

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

// La finestra "Apri" del sistema. Si accetta qualunque file, come su Android: lo zip o il file della storia.
fun pickFile(owner: Frame): ByteArray? {
    val dialog = FileDialog(owner, "Scegli lo zip del gioco o della traduzione", FileDialog.LOAD)
    dialog.isVisible = true
    val name = dialog.file ?: return null
    return File(dialog.directory, name).readBytes()
}
