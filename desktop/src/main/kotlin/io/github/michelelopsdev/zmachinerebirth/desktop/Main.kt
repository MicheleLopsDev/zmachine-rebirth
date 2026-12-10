package io.github.michelelopsdev.zmachinerebirth.desktop

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.michelelopsdev.zmachinerebirth.ui.App

fun main() {
    val sounds = DesktopSounds()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Z-Machine Rebirth",
            icon = painterResource("icon.png"),
            state = rememberWindowState(width = 1000.dp, height = 760.dp),
        ) {
            App(
                privateFolder = dataFolder(),
                appVersion = System.getProperty("zmr.version") ?: "",
                pickFile = { onPicked -> pickFile(window)?.let(onPicked) },
                playSound = { sounds.play(it) },
            )
        }
    }
}
