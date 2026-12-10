package io.github.michelelopsdev.zmachinerebirth.desktop

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import io.github.michelelopsdev.zmachinerebirth.contentpack.GameLibrary
import io.github.michelelopsdev.zmachinerebirth.contentpack.ImportResult
import io.github.michelelopsdev.zmachinerebirth.contentpack.importGame
import io.github.michelelopsdev.zmachinerebirth.contentpack.writeSettings
import io.github.michelelopsdev.zmachinerebirth.ui.App
import java.io.File
import java.nio.file.Files
import kotlin.test.Test

// Sul PC il comando parte con Invio e la freccia su ripesca l'ultimo (docs/36-versione-pc.md).
// Serve lo zip di Zork I indicato in local.properties: senza, il test non fa nulla.
@OptIn(ExperimentalTestApi::class)
class DesktopKeysTest {
    @Test
    fun `Invio manda il comando e la freccia su lo ripesca`() {
        val zip = System.getProperty("zmr.zork1.zip")?.let(::File)?.takeIf { it.isFile } ?: return
        val folder = Files.createTempDirectory("zmr").toString()
        GameLibrary(folder).install(importGame(zip.readBytes()) as ImportResult.Valid)
        writeSettings("$folder/settings.properties", mapOf("lastGameId" to "zork1", "animatedText" to "false"))

        runComposeUiTest {
            setContent { App(privateFolder = folder, appVersion = "test", pickFile = {}) }
            val field = onNode(hasSetTextAction())
            field.performTextInput("open mailbox")
            field.performKeyInput { pressKey(Key.Enter) }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("leaflet", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            field.performKeyInput { pressKey(Key.DirectionUp) }
            waitUntil(timeoutMillis = 5_000) { onAllNodes(hasSetTextAction() and hasText("open mailbox")).fetchSemanticsNodes().isNotEmpty() }
        }
    }
}
