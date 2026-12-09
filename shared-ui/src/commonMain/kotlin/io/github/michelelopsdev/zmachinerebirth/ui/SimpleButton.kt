package io.github.michelelopsdev.zmachinerebirth.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Un pulsante fatto solo con foundation, per non aggiungere la libreria Material.
@Composable
fun SimpleButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    BasicText(
        text = label,
        modifier = modifier
            .border(1.dp, Color.DarkGray)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}
