package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.Serializable

// Un passaggio fatto dal giocatore: dalla stanza from, andando in direction, è arrivato nella stanza to.
// Le stanze sono i numeri degli oggetti stanza del gioco.
@Serializable
data class MapPassage(val from: Int, val direction: String, val to: Int)

// La mappa si costruisce giocando, come su un quaderno: solo stanze visitate e passaggi fatti.
@Serializable
data class GameMap(val rooms: List<Int> = emptyList(), val passages: List<MapPassage> = emptyList()) {
    fun visit(room: Int): GameMap = if (room == 0 || room in rooms) this else copy(rooms = rooms + room)

    // Da chiamare dopo ogni comando, con il comando già in inglese ("go north", "n", "up").
    fun record(from: Int, englishCommand: String, to: Int): GameMap {
        val visited = visit(to)
        if (from == 0 || from == to) return visited
        val direction = movementDirection(englishCommand) ?: return visited
        val passage = MapPassage(from, direction, to)
        return if (passage in passages) visited else visited.copy(passages = visited.passages + passage)
    }
}

private val directionWords = mapOf(
    "north" to "north", "n" to "north",
    "south" to "south", "s" to "south",
    "east" to "east", "e" to "east",
    "west" to "west", "w" to "west",
    "northeast" to "ne", "ne" to "ne",
    "northwest" to "nw", "nw" to "nw",
    "southeast" to "se", "se" to "se",
    "southwest" to "sw", "sw" to "sw",
    "up" to "up", "u" to "up",
    "down" to "down", "d" to "down",
    "in" to "in", "enter" to "in",
    "out" to "out", "exit" to "out",
)

private val goVerbs = setOf("go", "walk", "run")

// Solo un comando di movimento conta: "north" o "go north". In "put sword in case" la "in" non è una direzione.
fun movementDirection(englishCommand: String): String? {
    val words = englishCommand.lowercase().split(" ").filter { it.isNotEmpty() }
    return when {
        words.size == 1 -> directionWords[words[0]]
        words.size == 2 && words[0] in goVerbs -> directionWords[words[1]]
        else -> null
    }
}
