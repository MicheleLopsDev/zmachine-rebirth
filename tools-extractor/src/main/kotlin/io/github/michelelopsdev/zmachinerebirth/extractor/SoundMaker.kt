package io.github.michelelopsdev.zmachinerebirth.extractor

import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

// I due campanellini dell'app sono generati da questo codice, quindi sono nostri e hanno la licenza dell'app
// (docs/33-suono-dei-comandi.md). Un campanellino è una somma di onde sinusoidali che si spengono piano:
// la nota principale più due armoniche "storte" (2,76 e 5,4 volte), come nelle campane vere.

private const val SAMPLE_RATE = 22050

// Una nota: quando parte (secondi), la frequenza (Hz), quanto è forte (0..1) e quanto presto si spegne.
class BellNote(val start: Double, val frequency: Double, val volume: Double, val decay: Double)

// Comando: tre note acute che salgono (Mi, Sol diesis, Si), una dopo l'altra.
val commandSound = listOf(
    BellNote(0.00, 1318.5, 0.30, 9.0),
    BellNote(0.07, 1661.2, 0.27, 9.0),
    BellNote(0.14, 1975.5, 0.25, 8.0),
)

// Risposta: due note morbide che scendono (Mi alto e La), più lente e più piano.
val answerSound = listOf(
    BellNote(0.00, 2637.0, 0.14, 6.0),
    BellNote(0.09, 1760.0, 0.18, 5.0),
)

// I campioni a 16 bit, da -1 a 1; si allunga finché l'ultima nota si è quasi spenta.
fun bellSamples(notes: List<BellNote>): DoubleArray {
    val length = notes.maxOf { it.start + 5.0 / it.decay }
    val samples = DoubleArray((length * SAMPLE_RATE).roundToInt())
    for (note in notes) {
        val first = (note.start * SAMPLE_RATE).roundToInt()
        for (index in first until samples.size) {
            val time = (index - first).toDouble() / SAMPLE_RATE
            // Un attacco di 3 millisecondi evita il "clic" all'inizio della nota.
            val attack = minOf(1.0, time / 0.003)
            val envelope = attack * exp(-note.decay * time)
            val wave = sin(2 * PI * note.frequency * time) +
                0.35 * sin(2 * PI * note.frequency * 2.76 * time) * exp(-2 * note.decay * time) +
                0.15 * sin(2 * PI * note.frequency * 5.4 * time) * exp(-3 * note.decay * time)
            samples[index] += note.volume * envelope * wave
        }
    }
    return samples
}

// File WAV mono a 16 bit: un'intestazione di 44 byte e poi i campioni.
fun wavBytes(samples: DoubleArray): ByteArray {
    val data = ByteArrayOutputStream()
    for (sample in samples) {
        val value = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).roundToInt()
        data.write(value and 0xff)
        data.write((value shr 8) and 0xff)
    }
    val pcm = data.toByteArray()
    val header = ByteArrayOutputStream()
    fun text(value: String) = header.write(value.toByteArray(Charsets.US_ASCII))
    fun int32(value: Int) = (0..3).forEach { header.write((value shr (8 * it)) and 0xff) }
    fun int16(value: Int) = (0..1).forEach { header.write((value shr (8 * it)) and 0xff) }
    text("RIFF"); int32(36 + pcm.size); text("WAVE")
    text("fmt "); int32(16); int16(1); int16(1); int32(SAMPLE_RATE); int32(SAMPLE_RATE * 2); int16(2); int16(16)
    text("data"); int32(pcm.size)
    return header.toByteArray() + pcm
}

// Scrive i due suoni nella cartella indicata, con i nomi che usa l'app Android (res/raw).
fun makeSounds(folder: File) {
    folder.mkdirs()
    File(folder, "sound_command.wav").writeBytes(wavBytes(bellSamples(commandSound)))
    File(folder, "sound_answer.wav").writeBytes(wavBytes(bellSamples(answerSound)))
    println("Scritti sound_command.wav e sound_answer.wav in ${folder.absolutePath}")
}
