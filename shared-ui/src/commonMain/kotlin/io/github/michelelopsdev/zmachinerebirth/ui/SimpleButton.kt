package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

// Un pulsante fatto solo con foundation, per non aggiungere la libreria Material.
// Una scelta attiva (selected) ha il bordo più spesso e del colore del testo.
@Composable
fun SimpleButton(
    label: String,
    palette: Palette,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    style: TextStyle = TextStyle(color = palette.text),
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    onClick: () -> Unit,
) {
    val border = if (selected) palette.text else palette.border
    BasicText(
        text = label,
        style = style,
        modifier = modifier
            .border(if (selected) 3.dp else 1.dp, border)
            .clickable(onClick = onClick)
            .padding(padding),
    )
}
