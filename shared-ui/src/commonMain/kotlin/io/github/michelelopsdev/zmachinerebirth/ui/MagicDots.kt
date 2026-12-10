package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

// Le stelline che si vedono mentre il gioco scrive (docs/34-scrittura-animata.md):
// tre stelle che si accendono una dopo l'altra e, sopra la terza, una scintilla che sale e svanisce.
@Composable
fun MagicDots(palette: Palette, style: TextStyle, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    // Un giro da 0 a 1 ogni 0,9 secondi: ogni stella ha il suo momento nel giro.
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
    )
    val starStyle = style.copy(color = palette.objectName)
    Row(modifier = modifier.padding(vertical = 4.dp)) {
        for (index in 0..2) {
            // Ogni stella è sfasata di un terzo di giro: cresce e si accende, poi torna piccola.
            val wave = (sin(2 * PI * (phase - index / 3.0)) + 1) / 2
            Box {
                BasicText(
                    "✦",
                    style = starStyle,
                    modifier = Modifier.padding(horizontal = 3.dp).graphicsLayer {
                        alpha = (0.25 + 0.75 * wave).toFloat()
                        scaleX = (0.6 + 0.6 * wave).toFloat()
                        scaleY = scaleX
                    },
                )
                if (index == 2) {
                    // La scintilla nasce dalla terza stella: sale e si spegne in un giro.
                    BasicText(
                        "✧",
                        style = starStyle,
                        modifier = Modifier.padding(horizontal = 3.dp).graphicsLayer {
                            translationY = -phase * 40f
                            translationX = phase * 14f
                            alpha = 1f - phase
                            scaleX = 0.5f
                            scaleY = 0.5f
                        },
                    )
                }
            }
        }
    }
}
