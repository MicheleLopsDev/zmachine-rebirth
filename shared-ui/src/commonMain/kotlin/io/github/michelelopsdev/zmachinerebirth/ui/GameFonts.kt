package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import io.github.michelelopsdev.zmachinerebirth.ui.resources.Res
import io.github.michelelopsdev.zmachinerebirth.ui.resources.atkinson_bold
import io.github.michelelopsdev.zmachinerebirth.ui.resources.atkinson_regular
import io.github.michelelopsdev.zmachinerebirth.ui.resources.ibmplexmono_bold
import io.github.michelelopsdev.zmachinerebirth.ui.resources.ibmplexmono_regular
import io.github.michelelopsdev.zmachinerebirth.ui.resources.jetbrainsmono_bold
import io.github.michelelopsdev.zmachinerebirth.ui.resources.jetbrainsmono_regular
import io.github.michelelopsdev.zmachinerebirth.ui.resources.literata_bold
import io.github.michelelopsdev.zmachinerebirth.ui.resources.literata_regular
import io.github.michelelopsdev.zmachinerebirth.ui.resources.opendyslexic_bold
import io.github.michelelopsdev.zmachinerebirth.ui.resources.opendyslexic_regular
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

// Nome, autore e licenza di ogni carattere stanno in fonts.json; la schermata Informazioni li mostra.
@Serializable
data class FontInfo(
    val id: String,
    val name: String,
    val author: String,
    val license: String,
    val licenseFile: String,
    val source: String,
)

fun loadFonts(): List<FontInfo> = Json.decodeFromString(readResourceText("fonts.json"))

// I file Regular e Bold di ogni carattere. Res è generata da Gradle dai file in composeResources/font,
// per questo il collegamento con fonts.json è qui e non nel JSON.
fun fontFiles(fontId: String): Pair<FontResource, FontResource>? = when (fontId) {
    "jetbrains-mono" -> Res.font.jetbrainsmono_regular to Res.font.jetbrainsmono_bold
    "ibm-plex-mono" -> Res.font.ibmplexmono_regular to Res.font.ibmplexmono_bold
    "literata" -> Res.font.literata_regular to Res.font.literata_bold
    "atkinson-hyperlegible-next" -> Res.font.atkinson_regular to Res.font.atkinson_bold
    "opendyslexic" -> Res.font.opendyslexic_regular to Res.font.opendyslexic_bold
    else -> null
}

@Composable
fun gameFontFamily(fontId: String): FontFamily {
    val (regular, bold) = fontFiles(fontId) ?: fontFiles(ReadingSettings().fontId)!!
    return FontFamily(Font(regular, FontWeight.Normal), Font(bold, FontWeight.Bold))
}

// Lo stile del testo del gioco, della riga di stato e del campo del comando.
@Composable
fun gameTextStyle(settings: ReadingSettings, palette: Palette): TextStyle = TextStyle(
    fontFamily = gameFontFamily(settings.fontId),
    fontWeight = if (settings.bold) FontWeight.Bold else FontWeight.Normal,
    fontSize = settings.fontSize.sp,
    lineHeight = (settings.fontSize * settings.lineHeight).sp,
    color = palette.text,
)
