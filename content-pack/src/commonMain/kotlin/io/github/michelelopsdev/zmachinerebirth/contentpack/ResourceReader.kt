package io.github.michelelopsdev.zmachinerebirth.contentpack

// Legge un file da src/commonMain/resources, che finisce dentro la libreria sia su Android sia su PC.
expect fun readResourceText(name: String): String
