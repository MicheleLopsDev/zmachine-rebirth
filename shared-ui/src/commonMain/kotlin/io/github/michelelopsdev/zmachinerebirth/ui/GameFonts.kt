package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import io.github.michelelopsdev.zmachinerebirth.ui.resources.Res
import io.github.michelelopsdev.zmachinerebirth.ui.resources.atkinson_bold
import io.github.michelelopsdev.zmachinerebirth.ui.resources.atkinson_bolditalic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.atkinson_italic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.ibmplexmono_bolditalic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.ibmplexmono_italic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.jetbrainsmono_bolditalic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.jetbrainsmono_italic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.literata_bolditalic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.literata_italic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.opendyslexic_bolditalic
import io.github.michelelopsdev.zmachinerebirth.ui.resources.opendyslexic_italic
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

// I quattro file di ogni carattere: normale, grassetto, corsivo, grassetto corsivo.
// Res è generata da Gradle dai file in composeResources/font, per questo il collegamento con fonts.json
// è qui e non nel JSON.
class FontFiles(val regular: FontResource, val bold: FontResource, val italic: FontResource, val boldItalic: FontResource)

fun fontFiles(fontId: String): FontFiles? = when (fontId) {
    "jetbrains-mono" -> FontFiles(
        Res.font.jetbrainsmono_regular, Res.font.jetbrainsmono_bold,
        Res.font.jetbrainsmono_italic, Res.font.jetbrainsmono_bolditalic,
    )
    "ibm-plex-mono" -> FontFiles(
        Res.font.ibmplexmono_regular, Res.font.ibmplexmono_bold,
        Res.font.ibmplexmono_italic, Res.font.ibmplexmono_bolditalic,
    )
    "literata" -> FontFiles(
        Res.font.literata_regular, Res.font.literata_bold,
        Res.font.literata_italic, Res.font.literata_bolditalic,
    )
    "atkinson-hyperlegible-next" -> FontFiles(
        Res.font.atkinson_regular, Res.font.atkinson_bold,
        Res.font.atkinson_italic, Res.font.atkinson_bolditalic,
    )
    "opendyslexic" -> FontFiles(
        Res.font.opendyslexic_regular, Res.font.opendyslexic_bold,
        Res.font.opendyslexic_italic, Res.font.opendyslexic_bolditalic,
    )
    else -> null
}

@Composable
fun gameFontFamily(fontId: String): FontFamily {
    val files = fontFiles(fontId) ?: fontFiles(ReadingSettings().fontId)!!
    return FontFamily(
        Font(files.regular, FontWeight.Normal),
        Font(files.bold, FontWeight.Bold),
        Font(files.italic, FontWeight.Normal, FontStyle.Italic),
        Font(files.boldItalic, FontWeight.Bold, FontStyle.Italic),
    )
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
