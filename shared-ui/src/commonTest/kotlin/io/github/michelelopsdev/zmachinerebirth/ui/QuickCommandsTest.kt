package io.github.michelelopsdev.zmachinerebirth.ui

import io.github.michelelopsdev.zmachinerebirth.contentpack.readResourceText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuickCommandsTest {
    private val italian = loadQuickCommands("it")
    private val english = loadQuickCommands("en")

    @Test
    fun `la rosa dei venti ha nove pulsanti in ogni lingua`() {
        assertEquals(9, italian.directions.size)
        assertEquals(9, english.directions.size)
    }

    @Test
    fun `le due lingue hanno gli stessi pulsanti`() {
        assertEquals(italian.vertical.size, english.vertical.size)
        assertEquals(italian.commands.map { it.needsObject }, english.commands.map { it.needsObject })
    }

    @Test
    fun `una lingua senza file usa i pulsanti in inglese`() {
        assertEquals(english, loadQuickCommands("xx"))
    }

    @Test
    fun `il gioco capisce ogni parola dei pulsanti italiani`() {
        val input = Json.parseToJsonElement(readResourceText("translations/zork1/input_it.json")).jsonObject
        val known = input.getValue("alone").jsonObject.keys + input.getValue("words").jsonObject.keys + "aiuto" + "mappa"
        val all = italian.directions + italian.vertical + italian.commands
        for (command in all) {
            val words = command.text.trim().split(" ")
            assertTrue(words.all { it in known }, "\"${command.text}\" non è in input_it.json")
        }
    }

    @Test
    fun `solo i comandi da completare finiscono con uno spazio`() {
        val all = italian.directions + italian.vertical + italian.commands + english.directions + english.vertical + english.commands
        for (command in all) assertEquals(command.needsObject, command.text.endsWith(" "), command.label)
    }
}
