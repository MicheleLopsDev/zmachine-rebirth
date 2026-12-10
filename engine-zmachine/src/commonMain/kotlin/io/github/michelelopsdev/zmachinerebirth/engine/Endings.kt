package io.github.michelelopsdev.zmachinerebirth.engine

// Il traduttore scrive le desinenze tra graffe, nell'ordine maschile, femminile, maschile plurale,
// femminile plurale: " è chius{o|a|i|e}." (docs/32-accordo-e-scelta-oggetti.md).
// Si sceglie la forma del genere dell'ultimo oggetto scritto nella frase; senza oggetto, la prima.
// Un a capo chiude la frase: dopo, l'oggetto di prima non conta più.
fun chooseEndings(text: String, gender: Gender?): String {
    if ('{' !in text) return text
    val result = StringBuilder()
    var current = gender
    var index = 0
    while (index < text.length) {
        val char = text[index]
        val end = if (char == '{') text.indexOf('}', index) else -1
        val forms = if (end > 0) text.substring(index + 1, end).split('|') else emptyList()
        if (forms.size == 4) {
            result.append(forms[formIndex(current)])
            index = end + 1
        } else {
            // Graffe senza quattro forme: si scrivono come sono.
            if (char == '\n') current = null
            result.append(char)
            index++
        }
    }
    return result.toString()
}

private fun formIndex(gender: Gender?): Int = when (gender) {
    Gender.FEMALE -> 1
    Gender.MALE_PLURAL -> 2
    Gender.FEMALE_PLURAL -> 3
    else -> 0
}
