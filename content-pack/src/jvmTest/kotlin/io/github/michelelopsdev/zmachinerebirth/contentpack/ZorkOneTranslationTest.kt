package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.ZMachine
import io.github.michelelopsdev.zmachinerebirth.engine.extractStrings
import java.io.File
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

// Una piccola traduzione fatta qui: il testo vero di strings_it.json non sta nel repository.
// Come ZorkOnePlayTest, gira solo se in local.properties c'è "zmr.zork1.zip".
class ZorkOneTranslationTest {
    @Test
    fun `Zork I risponde in italiano a un comando in italiano`() {
        val path = System.getProperty("zmr.zork1.zip")
        if (path == null) {
            println("ZorkOneTranslationTest saltato: manca zmr.zork1.zip in local.properties")
            return
        }
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        val english = buildCatalog(game.game, extractStrings(game.story))
        val italian = mapOf("small mailbox" to "cassetta delle lettere", "Opening the " to "Aprendo il ")
        val mailbox = english.strings.first { it.text == "small mailbox" }.objectNumber!!
        val catalog = english.copy(
            language = "it",
            strings = english.strings.map { string -> italian[string.text]?.let { string.copy(text = it) } ?: string },
        )
        val genders = ObjectGenders("zork1", "it", mapOf(mailbox.toString() to "f"))
        val input = parseInputWords(readResourceText("translations/zork1/input_it.json"))
        val words = input.copy(words = input.words + ("cassetta" to "mailbox"))

        val machine = ZMachine(game.story)
        machine.translation = buildTranslation(catalog, genders, words)
        machine.run()
        machine.takeOutput()
        machine.provideInput("Apri la cassetta")
        machine.run()
        val output = machine.takeOutput()
        assertTrue("Aprendo la cassetta delle lettere" in output, output)
    }

    @Test
    fun `l'aggettivo dopo il nome si accorda con l'oggetto`() {
        val path = System.getProperty("zmr.zork1.zip") ?: return
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        val english = buildCatalog(game.game, extractStrings(game.story))
        val italian = mapOf("small mailbox" to "cassetta delle lettere", " is closed." to " è chius{o|a|i|e}.")
        val mailbox = english.strings.first { it.text == "small mailbox" }.objectNumber!!
        val catalog = english.copy(
            language = "it",
            strings = english.strings.map { string -> italian[string.text]?.let { string.copy(text = it) } ?: string },
        )
        val genders = ObjectGenders("zork1", "it", mapOf(mailbox.toString() to "f"))
        val input = parseInputWords(readResourceText("translations/zork1/input_it.json"))
        val words = input.copy(words = input.words + ("cassetta" to "mailbox"))

        val machine = ZMachine(game.story)
        machine.translation = buildTranslation(catalog, genders, words)
        machine.run()
        machine.takeOutput()
        machine.provideInput("esamina la cassetta")
        machine.run()
        val output = machine.takeOutput()
        assertTrue("cassetta delle lettere è chiusa." in output, output)
    }

    @Test
    fun `senza il nome nella risposta vale l'oggetto del comando`() {
        val path = System.getProperty("zmr.zork1.zip") ?: return
        val game = assertIs<ImportResult.Valid>(importGame(File(path).readBytes()))
        val english = buildCatalog(game.game, extractStrings(game.story))
        val italian = mapOf("It is already open." to "{È|È|Sono|Sono} già apert{o|a|i|e}.")
        val mailbox = english.strings.first { it.text == "small mailbox" }.objectNumber!!
        val catalog = english.copy(
            language = "it",
            strings = english.strings.map { string -> italian[string.text]?.let { string.copy(text = it) } ?: string },
        )
        val genders = ObjectGenders("zork1", "it", mapOf(mailbox.toString() to "f"))
        val machine = ZMachine(game.story)
        machine.translation = buildTranslation(catalog, genders, null)
        machine.directObjectVariable = loadSupportedGames().first { it.id == "zork1" }.directObjectVariable
        machine.run()
        machine.takeOutput()
        machine.provideInput("open mailbox")
        machine.run()
        machine.takeOutput()
        machine.provideInput("open mailbox")
        machine.run()
        val output = machine.takeOutput()
        assertTrue("È già aperta." in output, output)
    }
}
