package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.RunState
import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine
import io.github.michelelopsdev.zmachinerebirth.engine.markedObject
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

// Come ZorkOneArchiveTest, gira solo se in local.properties c'è "zmr.zork1.zip".
class ZorkOnePlayTest {
    @Test
    fun `le prime mosse di Zork I funzionano`() {
        val path = System.getProperty("zmr.zork1.zip")
        if (path == null) {
            println("ZorkOnePlayTest saltato: manca zmr.zork1.zip in local.properties")
            return
        }
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        val machine = ZMachine(game.story)

        assertEquals(RunState.WAITING_FOR_INPUT, machine.run())
        assertTrue("West of House" in machine.takeOutput())

        machine.provideInput("open mailbox")
        machine.run()
        assertTrue("leaflet" in machine.takeOutput())

        machine.provideInput("south")
        machine.run()
        assertTrue("South of House" in machine.takeOutput())
        assertTrue("South of House" in machine.statusLine())
    }

    private fun startZorkOne(): ZMachine? {
        val path = System.getProperty("zmr.zork1.zip") ?: return null
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        return ZMachine(game.story).also { it.run(); it.takeOutput() }
    }

    private fun ZMachine.command(line: String): String {
        provideInput(line)
        run()
        return takeOutput()
    }

    @Test
    fun `save e restore del gioco riportano al punto salvato`() {
        val machine = startZorkOne() ?: return
        var saved: ByteArray? = null
        machine.onSave = { data -> saved = data; true }
        machine.onRestore = { saved }

        assertTrue("Ok" in machine.command("save"))
        machine.command("south")
        assertTrue("South of House" in machine.statusLine())
        assertTrue("Ok" in machine.command("restore"))
        assertTrue("West of House" in machine.statusLine())
    }

    @Test
    fun `una partita ripresa dal salvataggio automatico continua da dove era`() {
        val machine = startZorkOne() ?: return
        machine.command("open mailbox")
        machine.command("south")
        val autosave = assertNotNull(machine.autosave())

        val resumed = startZorkOne() ?: return
        assertTrue(resumed.resume(autosave))
        assertEquals(RunState.WAITING_FOR_INPUT, resumed.run())
        assertTrue("South of House" in resumed.statusLine())
        assertTrue("Behind House" in resumed.command("east"))
    }

    @Test
    fun `gli oggetti sono marcati e le stanze no`() {
        val path = System.getProperty("zmr.zork1.zip") ?: return
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        val machine = ZMachine(game.story)
        machine.markObjectNames = true
        machine.run()
        val start = machine.takeOutput()
        assertTrue(markedObject("small mailbox", "mailbox") in start, start)
        assertTrue("West of House\n" in start, start)
        for (line in listOf("south", "east", "open window", "enter")) machine.command(line)
        machine.provideInput("look")
        machine.run()
        val kitchen = machine.takeOutput()
        assertTrue(markedObject("brown sack", "sack") in kitchen, kitchen)
        assertTrue(markedObject("glass bottle", "bottle") in kitchen, kitchen)
    }

    @Test
    fun `la mappa ricorda il giro intorno alla casa`() {
        val machine = startZorkOne() ?: return
        var map = GameMap().visit(machine.currentRoom())
        for (command in listOf("north", "east", "open window", "go in", "up")) {
            val from = machine.currentRoom()
            machine.command(command)
            map = map.record(from, command, machine.currentRoom())
        }
        val labels = MapLabels("up", "down", "in", "out")
        val drawing = drawMap(map, machine.currentRoom(), { machine.roomName(it) }, labels)
        drawing.forEach { println(it) }
        assertEquals(5, map.rooms.size)
        assertEquals(4, map.passages.size)
        assertTrue(drawing.any { it.startsWith("+  Attic (down: Kitchen)") })
        assertTrue(drawing.any { it.startsWith("1  Kitchen (up: Attic") })
    }
}
