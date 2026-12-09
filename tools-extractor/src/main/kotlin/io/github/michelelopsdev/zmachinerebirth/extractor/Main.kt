package io.github.michelelopsdev.zmachinerebirth.extractor

import java.io.File

// Segnaposto della fase 0: per ora controlla solo che il file indicato esista.
fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("Uso: tools-extractor <percorso del file .z3>")
        return
    }
    val storyFile = File(args[0])
    println(if (storyFile.exists()) "Trovato: ${storyFile.name} (${storyFile.length()} byte)" else "File non trovato: ${storyFile.path}")
}
