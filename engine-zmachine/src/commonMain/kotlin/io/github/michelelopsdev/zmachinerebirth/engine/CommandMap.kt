package io.github.michelelopsdev.zmachinerebirth.engine

// Trasforma il comando del giocatore nelle parole inglesi che il gioco conosce:
// "apri la cassetta" diventa "open mailbox". Le parole sconosciute passano così come sono,
// quindi anche i comandi in inglese continuano a funzionare.
class CommandMap(
    // Parole da togliere prima di tutto, come gli articoli.
    private val ignored: Set<String>,
    // Usate solo quando il comando è una parola sola: "e" da sola è "est", in una frase è "e".
    private val alone: Map<String, String>,
    // Le chiavi possono avere più parole, scritte senza le parole ignorate:
    // "porta legno" vale per "porta di legno". Vince la chiave più lunga.
    private val words: Map<String, String>,
) {
    private val longestKey = words.keys.maxOfOrNull { it.split(" ").size } ?: 1

    fun toEnglish(line: String): String {
        val all = splitInput(line)
        if (all.size == 1) {
            alone[all[0]]?.let { return it }
        }
        val input = all.filter { it !in ignored }
        val result = mutableListOf<String>()
        var index = 0
        while (index < input.size) {
            val length = (minOf(longestKey, input.size - index) downTo 1).firstOrNull { length ->
                input.subList(index, index + length).joinToString(" ") in words
            }
            if (length != null) {
                result += words.getValue(input.subList(index, index + length).joinToString(" "))
                index += length
            } else {
                result += input[index]
                index++
            }
        }
        return result.joinToString(" ")
    }

    // Le parole del giocatore che diventano questa parola inglese: "sack" -> "sacco".
    fun wordsFor(english: String): List<String> = words.filterValues { it == english }.keys.toList()

    fun knows(word: String): Boolean = word in words || word in alone

    // Minuscole e senza accenti, perché il dizionario del gioco non li ha;
    // l'apostrofo separa ("l'uovo") e virgola e punto restano parole a sé.
    private fun splitInput(line: String): List<String> =
        line.lowercase()
            .map { accents[it] ?: it }
            .joinToString("")
            .replace("'", " ")
            .replace(",", " , ")
            .replace(".", " . ")
            .split(" ")
            .filter { it.isNotEmpty() }

    private val accents = mapOf('à' to 'a', 'è' to 'e', 'é' to 'e', 'ì' to 'i', 'ò' to 'o', 'ó' to 'o', 'ù' to 'u')
}
