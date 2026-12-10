package io.github.michelelopsdev.zmachinerebirth.contentpack

import io.github.michelelopsdev.zmachinerebirth.engine.HEADER_SIZE
import io.github.michelelopsdev.zmachinerebirth.engine.calculateChecksum
import io.github.michelelopsdev.zmachinerebirth.engine.readStoryHeader

// Il controllo bloccante dell'importazione (docs/09-giochi-supportati.md, §2):
// solo se tutti i passi vanno a buon fine il gioco può essere installato.
fun importGame(file: ByteArray, games: List<SupportedGame> = loadSupportedGames()): ImportResult {
    val game: SupportedGame
    val story: ByteArray

    if (isZipArchive(file)) {
        val archiveSha256 = sha256Hex(file)
        game = games.find { it.archiveSha256 == archiveSha256 }
            ?: return ImportResult.Rejected(RejectReason.UNKNOWN_ARCHIVE)
        story = readZipEntry(file, game.storyPathInArchive)
            ?: return ImportResult.Rejected(RejectReason.MISSING_STORY)
        if (sha256Hex(story) != game.storySha256) {
            return ImportResult.Rejected(RejectReason.UNKNOWN_STORY)
        }
    } else {
        // Un file della storia già estratto: si saltano i controlli sullo zip.
        val storySha256 = sha256Hex(file)
        game = games.find { it.storySha256 == storySha256 }
            ?: return ImportResult.Rejected(RejectReason.UNKNOWN_STORY)
        story = file
    }

    if (story.size < HEADER_SIZE) {
        return ImportResult.Rejected(RejectReason.HEADER_MISMATCH)
    }
    val header = readStoryHeader(story)
    val expectedChecksum = game.checksum.toInt(16)
    val headerMatches = header.version == game.version &&
        header.release == game.release &&
        header.serial == game.serial &&
        header.checksum == expectedChecksum &&
        calculateChecksum(story, header.fileLength) == expectedChecksum
    if (!headerMatches) {
        return ImportResult.Rejected(RejectReason.HEADER_MISMATCH)
    }
    return ImportResult.Valid(game, story, header)
}

// Ogni file zip inizia con le lettere "PK" seguite dai byte 3 e 4.
internal fun isZipArchive(file: ByteArray): Boolean =
    file.size >= 4 && file[0] == 0x50.toByte() && file[1] == 0x4B.toByte() &&
        file[2] == 0x03.toByte() && file[3] == 0x04.toByte()
