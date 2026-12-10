package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText

private const val ZORK_LICENSE = "zork-mit"

// Versione, licenza dell'app, marchi e crediti dei caratteri. L'OFL chiede che il testo della licenza
// viaggi con i caratteri: si può leggere qui per intero.
@Composable
fun AboutScreen(appVersion: String, fonts: List<FontInfo>, palette: Palette, text: UiText, onBack: () -> Unit) {
    val about = remember { loadAboutText() }
    val bodyStyle = TextStyle(color = palette.text, fontSize = 15.sp)
    val titleStyle = TextStyle(color = palette.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    var shownLicense by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SimpleButton(text.close, palette, onClick = onBack)
            Spacer(Modifier.width(16.dp))
            BasicText(about.title, style = TextStyle(color = palette.text, fontSize = 24.sp))
        }
        Spacer(Modifier.height(16.dp))
        BasicText("${text.appTitle} — ${about.version} $appVersion", style = titleStyle)
        Spacer(Modifier.height(8.dp))
        BasicText(about.license, style = bodyStyle)
        Spacer(Modifier.height(8.dp))
        BasicText(about.sourceCode, style = bodyStyle)
        Spacer(Modifier.height(8.dp))
        BasicText(about.trademarks, style = bodyStyle)

        // La traduzione viene dai testi di Zork, pubblicati con licenza MIT: la nota viaggia con l'app.
        Spacer(Modifier.height(24.dp))
        BasicText(about.translationsTitle, style = titleStyle)
        Spacer(Modifier.height(8.dp))
        BasicText(about.translations, style = bodyStyle)
        Spacer(Modifier.height(6.dp))
        val isZorkLicenseShown = shownLicense == ZORK_LICENSE
        SimpleButton(if (isZorkLicenseShown) about.hideLicense else about.showLicense, palette) {
            shownLicense = if (isZorkLicenseShown) null else ZORK_LICENSE
        }
        if (isZorkLicenseShown) {
            Spacer(Modifier.height(6.dp))
            BasicText(readResourceText(about.translationsLicenseFile), style = TextStyle(color = palette.text, fontSize = 12.sp))
        }

        Spacer(Modifier.height(24.dp))
        BasicText(about.fontsTitle, style = titleStyle)
        for (font in fonts) {
            Spacer(Modifier.height(12.dp))
            BasicText("${font.name} — ${font.author}\n${font.license}\n${font.source}", style = bodyStyle)
            Spacer(Modifier.height(6.dp))
            val isShown = shownLicense == font.id
            SimpleButton(if (isShown) about.hideLicense else about.showLicense, palette) {
                shownLicense = if (isShown) null else font.id
            }
            if (isShown) {
                Spacer(Modifier.height(6.dp))
                BasicText(readResourceText(font.licenseFile), style = TextStyle(color = palette.text, fontSize = 12.sp))
            }
        }
    }
}
