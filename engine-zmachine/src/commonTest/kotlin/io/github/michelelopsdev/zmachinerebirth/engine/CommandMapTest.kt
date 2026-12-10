package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class CommandMapTest {
    private val commands = CommandMap(
        ignored = setOf("il", "la", "l", "lo", "di"),
        alone = mapOf("e" to "east", "i" to "inventory"),
        words = mapOf(
            "apri" to "open",
            "cassetta" to "mailbox",
            "e" to "and",
            "prendi" to "take",
            "uovo" to "egg",
            "spada" to "sword",
            "guarda sotto" to "look under",
            "tappeto" to "rug",
            "porta" to "door",
            "porta legno" to "wooden door",
        ),
    )

    @Test
    fun translatesWordsAndDropsArticles() {
        assertEquals("open mailbox", commands.toEnglish("Apri la cassetta"))
    }

    @Test
    fun splitsElision() {
        assertEquals("take egg", commands.toEnglish("prendi l'uovo"))
    }

    @Test
    fun longerPhraseWins() {
        assertEquals("look under rug", commands.toEnglish("guarda sotto il tappeto"))
    }

    @Test
    fun phraseKeysSkipIgnoredWords() {
        assertEquals("open wooden door", commands.toEnglish("apri la porta di legno"))
        assertEquals("open door", commands.toEnglish("apri la porta"))
    }

    @Test
    fun singleWordUsesAloneMap() {
        assertEquals("east", commands.toEnglish("e"))
        assertEquals("take sword and egg", commands.toEnglish("prendi spada e uovo"))
    }

    @Test
    fun unknownWordsPassThrough() {
        assertEquals("open window", commands.toEnglish("open window"))
    }

    @Test
    fun separatesCommasAndRemovesAccents() {
        assertEquals("take sword , egg", commands.toEnglish("prendi spada, uovo"))
        assertEquals("perche", commands.toEnglish("perché"))
    }

    @Test
    fun `si ritrovano le parole italiane di una parola inglese`() {
        assertEquals(listOf("cassetta"), commands.wordsFor("mailbox"))
        assertEquals(emptyList(), commands.wordsFor("lantern"))
    }

    @Test
    fun `una parola è conosciuta se è tra le parole o tra quelle da sole`() {
        assertEquals(true, commands.knows("spada"))
        assertEquals(true, commands.knows("i"))
        assertEquals(false, commands.knows("lanterna"))
    }
}
