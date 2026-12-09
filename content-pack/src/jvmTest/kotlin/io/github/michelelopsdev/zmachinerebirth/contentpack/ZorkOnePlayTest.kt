package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.RunState
import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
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
}
