package io.github.michelelopsdev.zmachinerebirth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.ui.App

class MainActivity : ComponentActivity() {
    private var onFilePicked: ((ByteArray) -> Unit)? = null

    // Il selettore di sistema (Storage Access Framework): memoria interna o SD, senza chiedere permessi.
    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val content = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (content != null) onFilePicked?.invoke(content)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val library = GameLibrary(filesDir.path)
        setContent {
            App(library) { onPicked ->
                onFilePicked = onPicked
                // Lo zip e il file della storia non hanno un tipo MIME preciso: si accetta qualunque file.
                openDocument.launch(arrayOf("*/*"))
            }
        }
    }
}
