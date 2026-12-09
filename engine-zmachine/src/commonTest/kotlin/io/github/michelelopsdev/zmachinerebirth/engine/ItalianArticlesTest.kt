package io.github.michelelopsdev.zmachinerebirth.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class ItalianArticlesTest {
    private fun fixed(before: String, name: String, gender: Gender): String {
        val output = StringBuilder(before)
        fixItalianArticle(output, name, gender)
        return output.toString() + name
    }

    @Test
    fun definiteArticleFollowsGender() {
        assertEquals("La lampada", fixed("Il ", "lampada", Gender.FEMALE))
        assertEquals("Prendi l'uovo", fixed("Prendi il ", "uovo", Gender.MALE))
        assertEquals("Lo specchio", fixed("Il ", "specchio", Gender.MALE))
        assertEquals("gli zaffiri", fixed("il ", "zaffiri", Gender.MALE_PLURAL))
        assertEquals("le monete", fixed("il ", "monete", Gender.FEMALE_PLURAL))
    }

    @Test
    fun articulatedPrepositions() {
        assertEquals("dentro della teca", fixed("dentro del ", "teca", Gender.FEMALE))
        assertEquals("nell'acqua", fixed("nel ", "acqua", Gender.FEMALE))
    }

    @Test
    fun indefiniteArticle() {
        assertEquals("C'è un'ascia", fixed("C'è un ", "ascia", Gender.FEMALE))
        assertEquals("uno scheletro", fixed("un ", "scheletro", Gender.MALE))
    }

    @Test
    fun otherWordsAreLeftAlone() {
        assertEquals("Vedi lampada", fixed("Vedi ", "lampada", Gender.FEMALE))
        assertEquals("Illampada", fixed("Il", "lampada", Gender.FEMALE))
    }
}
