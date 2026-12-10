package io.github.michelelopsdev.zmachinerebirth.contentpack

// Le parole della legenda per le direzioni che non stanno sulla griglia, nella lingua dell'interfaccia.
class MapLabels(val up: String, val down: String, val inside: String, val outside: String)

// Si disegnano le stanze fino a due passi dalla stanza attuale (docs/26-mappa.md).
const val MAP_RADIUS = 2

// Colonne tra il centro di una stanza e quello della vicina, e righe tra una stanza e l'altra.
private const val CELL_WIDTH = 7
private const val CELL_HEIGHT = 2

private data class Point(val x: Int, val y: Int)

private val offsets = mapOf(
    "north" to Point(0, -1), "south" to Point(0, 1), "east" to Point(1, 0), "west" to Point(-1, 0),
    "ne" to Point(1, -1), "nw" to Point(-1, -1), "se" to Point(1, 1), "sw" to Point(-1, 1),
)

private val opposites = mapOf(
    "north" to "south", "south" to "north", "east" to "west", "west" to "east",
    "ne" to "sw", "sw" to "ne", "nw" to "se", "se" to "nw",
    "up" to "down", "down" to "up", "in" to "out", "out" to "in",
)

// La mappa dei dintorni in ASCII, con "+" sulla stanza attuale e i numeri delle altre,
// seguita dalla legenda con i nomi. roomName dà il nome di una stanza come lo scrive il gioco.
fun drawMap(map: GameMap, current: Int, roomName: (Int) -> String, labels: MapLabels): List<String> {
    // Un passaggio fatto vale anche al contrario: se dalla cucina a ovest c'è il soggiorno,
    // dal soggiorno a est c'è la cucina.
    val links = map.passages + map.passages.mapNotNull { passage ->
        opposites[passage.direction]?.let { MapPassage(passage.to, it, passage.from) }
    }

    // Si parte dalla stanza attuale e ci si allarga di un passo alla volta: nearby sono le stanze
    // della legenda. Sulla griglia vanno solo quelle raggiunte con una direzione della bussola da una stanza
    // già disegnata, e solo se la casella è libera (in Zork est e poi ovest non riportano sempre indietro).
    val nearby = mutableListOf(current)
    val positions = linkedMapOf(current to Point(0, 0))
    var frontier = listOf(current)
    repeat(MAP_RADIUS) {
        val next = mutableListOf<Int>()
        for (room in frontier) {
            for (link in links.filter { it.from == room }) {
                if (link.to in nearby) continue
                nearby.add(link.to)
                next.add(link.to)
                val offset = offsets[link.direction] ?: continue
                val from = positions[room] ?: continue
                val target = Point(from.x + offset.x, from.y + offset.y)
                if (target !in positions.values) positions[link.to] = target
            }
        }
        frontier = next
    }
    val numbers = nearby.drop(1).withIndex().associate { (index, room) -> room to index + 1 }

    val size = MAP_RADIUS * 2 + 1
    val canvas = Array((size - 1) * CELL_HEIGHT + 1) { CharArray((size - 1) * CELL_WIDTH + 6) { ' ' } }
    fun column(point: Point) = (point.x + MAP_RADIUS) * CELL_WIDTH + 2
    fun row(point: Point) = (point.y + MAP_RADIUS) * CELL_HEIGHT

    // Prima i collegamenti, poi le stanze, che li coprono dove si toccano.
    for (link in links) {
        val offset = offsets[link.direction] ?: continue
        val from = positions[link.from] ?: continue
        val to = positions[link.to] ?: continue
        if (to != Point(from.x + offset.x, from.y + offset.y)) continue
        when {
            offset.y == 0 -> {
                val left = minOf(column(from), column(to))
                for (col in left + 2..left + CELL_WIDTH - 2) canvas[row(from)][col] = '-'
            }
            offset.x == 0 -> canvas[minOf(row(from), row(to)) + 1][column(from)] = '|'
            else -> {
                val middleRow = minOf(row(from), row(to)) + 1
                val middleColumn = (column(from) + column(to)) / 2
                canvas[middleRow][middleColumn] = if (offset.x * offset.y < 0) '/' else '\\'
            }
        }
    }
    for ((room, point) in positions) {
        var label = if (room == current) "[+]" else "[${numbers.getValue(room)}]"
        if (links.any { it.from == room && it.direction == "up" }) label += "^"
        if (links.any { it.from == room && it.direction == "down" }) label += "v"
        val start = column(point) - 1
        for ((index, char) in label.withIndex()) {
            if (start + index < canvas[0].size) canvas[row(point)][start + index] = char
        }
    }

    val drawing = canvas.map { String(it).trimEnd() }.dropWhile { it.isBlank() }.dropLastWhile { it.isBlank() }
    val indent = drawing.filter { it.isNotBlank() }.minOf { line -> line.indexOfFirst { it != ' ' } }
    val legend = nearby.map { room ->
        val mark = if (room == current) "+" else numbers.getValue(room).toString()
        mark.padEnd(3) + roomName(room) + otherExits(room, links, roomName, labels)
    }
    return drawing.map { it.drop(indent) } + "" + legend
}

// Su, giù, dentro e fuori non hanno posto sulla griglia: si scrivono accanto al nome, nella legenda.
private fun otherExits(room: Int, links: List<MapPassage>, roomName: (Int) -> String, labels: MapLabels): String {
    val words = mapOf("up" to labels.up, "down" to labels.down, "in" to labels.inside, "out" to labels.outside)
    val exits = links.filter { it.from == room && it.direction in words }
        .map { "${words.getValue(it.direction)}: ${roomName(it.to)}" }
        .distinct()
    return if (exits.isEmpty()) "" else " (" + exits.joinToString(", ") + ")"
}
