package io.github.michelelopsdev.zmachinerebirth.ui

// I comandi della partita, dal più vecchio al più recente.
// previous() va indietro di uno a ogni chiamata e si ferma al primo; add() riparte dal più recente.
class CommandHistory(commands: List<String> = emptyList()) {
    private val commands = commands.toMutableList()
    private var position = this.commands.size

    fun add(command: String) {
        val trimmed = command.trim()
        if (trimmed.isNotEmpty() && commands.lastOrNull() != trimmed) commands.add(trimmed)
        position = commands.size
    }

    fun previous(): String? {
        if (commands.isEmpty()) return null
        if (position > 0) position--
        return commands[position]
    }
}
