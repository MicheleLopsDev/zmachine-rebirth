package io.github.michelelopsdev.zmachinerebirth

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import io.github.michelelopsdev.zmachinerebirth.ui.App

class MainActivity : ComponentActivity() {
    private var onFilePicked: ((ByteArray) -> Unit)? = null
    private lateinit var sounds: Sounds

    // Il selettore di sistema (Storage Access Framework): memoria interna o SD, senza chiedere permessi.
    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val content = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (content != null) onFilePicked?.invoke(content)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // getPackageInfo con un Int è deprecato dalla API 33, ma è l'unico che esiste anche sulla API 23.
        @Suppress("DEPRECATION")
        val appVersion = packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        sounds = Sounds(this)
        setContent {
            App(
                privateFolder = filesDir.path,
                appVersion = appVersion,
                pickFile = { onPicked ->
                    onFilePicked = onPicked
                    // Lo zip e il file della storia non hanno un tipo MIME preciso: si accetta qualunque file.
                    openDocument.launch(arrayOf("*/*"))
                },
                onDarkThemeChanged = { isDark -> showSystemBars(isDark) },
                playSound = { sounds.play(it) },
            )
        }
    }

    override fun onDestroy() {
        sounds.release()
        super.onDestroy()
    }

    // Barre di sistema trasparenti, con icone chiare sul tema scuro e scure sul tema chiaro.
    private fun showSystemBars(isDark: Boolean) {
        val style = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
