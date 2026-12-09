package io.github.michelelopsdev.zmachinerebirth.engine

// Il gioco scrive l'articolo e poi il nome dell'oggetto: "Il " + "lampada".
// Prima di scrivere il nome si guarda l'articolo appena scritto e lo si accorda all'oggetto: "La lampada".
// Ogni riga ha le forme nell'ordine: il, lo, l', la, i, gli, le.
private val definiteArticles = listOf(
    listOf("il", "lo", "l'", "la", "i", "gli", "le"),
    listOf("del", "dello", "dell'", "della", "dei", "degli", "delle"),
    listOf("al", "allo", "all'", "alla", "ai", "agli", "alle"),
    listOf("dal", "dallo", "dall'", "dalla", "dai", "dagli", "dalle"),
    listOf("nel", "nello", "nell'", "nella", "nei", "negli", "nelle"),
    listOf("sul", "sullo", "sull'", "sulla", "sui", "sugli", "sulle"),
)

private val indefiniteArticles = setOf("un", "uno", "un'", "una")

private const val VOWELS = "aeiouàèéìòù"

fun fixItalianArticle(output: StringBuilder, name: String, gender: Gender) {
    if (output.isEmpty() || name.isEmpty()) return
    val last = output.last()
    if (last != ' ' && last != '\'') return
    var start = output.length - 1
    while (start > 0 && output[start - 1].isLetter()) start--
    val written = output.substring(start)
    val article = written.trimEnd().lowercase()

    val replacement = definiteArticles.firstOrNull { article in it }?.get(definiteForm(name, gender))
        ?: if (article in indefiniteArticles) indefiniteArticle(name, gender) else null
    if (replacement == null || replacement == article) return

    var fixed = if (replacement.endsWith("'")) replacement else "$replacement "
    if (written.first().isUpperCase()) fixed = fixed.replaceFirstChar { it.uppercase() }
    output.setLength(start)
    output.append(fixed)
}

// La posizione nella riga degli articoli: dipende dal genere e da come inizia il nome.
private fun definiteForm(name: String, gender: Gender): Int {
    val vowel = startsWithVowel(name)
    val strong = startsLikeLo(name)
    return when (gender) {
        Gender.MALE -> if (vowel) 2 else if (strong) 1 else 0
        Gender.FEMALE -> if (vowel) 2 else 3
        Gender.MALE_PLURAL -> if (vowel || strong) 5 else 4
        Gender.FEMALE_PLURAL -> 6
    }
}

// Al plurale l'articolo indeterminativo non c'è: si lascia quello scritto dal traduttore.
private fun indefiniteArticle(name: String, gender: Gender): String? = when (gender) {
    Gender.MALE -> if (startsLikeLo(name)) "uno" else "un"
    Gender.FEMALE -> if (startsWithVowel(name)) "un'" else "una"
    else -> null
}

private fun startsWithVowel(name: String) = name.first().lowercaseChar() in VOWELS

// Vogliono "lo": s seguita da consonante, z, gn, ps, pn, x, y.
private fun startsLikeLo(name: String): Boolean {
    val start = name.lowercase()
    if (start.startsWith("s") && start.length > 1 && start[1] !in VOWELS) return true
    return listOf("z", "gn", "ps", "pn", "x", "y").any { start.startsWith(it) }
}
