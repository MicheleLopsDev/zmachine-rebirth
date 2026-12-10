package io.github.michelelopsdev.zmachinerebirth.contentpack

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GameMapTest {
    @Test
    fun `le direzioni si riconoscono anche abbreviate o con go`() {
        assertEquals("north", movementDirection("north"))
        assertEquals("north", movementDirection("n"))
        assertEquals("ne", movementDirection("go northeast"))
        assertEquals("up", movementDirection("u"))
        assertEquals("in", movementDirection("enter"))
    }

    @Test
    fun `un comando che non è un movimento non è una direzione`() {
        assertNull(movementDirection("put sword in case"))
        assertNull(movementDirection("open window"))
        assertNull(movementDirection("pray"))
    }

    @Test
    fun `un passaggio si registra una volta sola`() {
        val map = GameMap().visit(1).record(1, "north", 2).record(2, "south", 1).record(1, "go north", 2)
        assertEquals(listOf(1, 2), map.rooms)
        assertEquals(listOf(MapPassage(1, "north", 2), MapPassage(2, "south", 1)), map.passages)
    }

    @Test
    fun `un cambio di stanza senza direzione registra solo la stanza`() {
        val map = GameMap().visit(1).record(1, "pray", 7)
        assertEquals(listOf(1, 7), map.rooms)
        assertEquals(emptyList(), map.passages)
    }

    @Test
    fun `restare nella stessa stanza non cambia nulla`() {
        val map = GameMap().visit(1)
        assertEquals(map, map.record(1, "north", 1))
    }

    @Test
    fun `la mappa si scrive e si rilegge in JSON`() {
        val map = GameMap().visit(1).record(1, "east", 2)
        assertEquals(map, Json.decodeFromString<GameMap>(Json.encodeToString(map)))
    }
}
