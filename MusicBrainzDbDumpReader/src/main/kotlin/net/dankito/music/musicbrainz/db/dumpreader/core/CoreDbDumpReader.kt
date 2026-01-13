package net.dankito.music.musicbrainz.db.dumpreader.core

import de.siegmar.fastcsv.reader.CsvReader
import de.siegmar.fastcsv.reader.CsvRecord
import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.music.musicbrainz.db.dumpreader.PostgresRecordMapper
import net.dankito.music.musicbrainz.db.dumpreader.core.entity.Entity
import net.dankito.music.musicbrainz.db.dumpreader.serialization.Serializer
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import java.io.BufferedInputStream
import java.io.InputStream
import java.nio.file.Path
import java.text.DecimalFormat
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes

open class CoreDbDumpReader(
    protected val mapper: PostgresRecordMapper = PostgresRecordMapper(),
    protected val serializer: Serializer = Serializer.Default,
) {

    companion object {
        // the official Postgres CSV format is:
        // delimiter: tab \t
        // quote char: null
        // escape char: backslash \
        private val CsvReaderBuilder = CsvReader.builder().fieldSeparator('\t').quoteCharacter('\b') // choose a quote character that is not used in data

        private val countFormatter = DecimalFormat("#,###")
    }

    protected val log by logger()


    open fun readCoreDbDump(coreDbDump: InputStream, outputDirectory: Path) = Stopwatch.logDuration("readCoreDbDump()") {
        readEntries(assertTarStream(coreDbDump)) { stream, entry -> when (entry) {
            "artist" -> readArtistEntities(stream, outputDirectory)
            "artist_credit" -> readArtistCreditEntities(stream, outputDirectory)
            "artist_credit_name" -> readArtistCreditNameEntities(stream, outputDirectory)

            "recording" -> readRecordingEntities(stream, outputDirectory)
            "recording_alias" -> readRecordingAliasEntities(stream, outputDirectory)
        } }
    }


    protected open fun readArtistEntities(stream: InputStream, outputDirectory: Path) {
        readEntities(stream, outputDirectory, "artist", true) { mapper.readArtistRecord(it) }
    }

    protected open fun readArtistCreditEntities(stream: InputStream, outputDirectory: Path) {
        readEntities(stream, outputDirectory, "artistCredit", true) { mapper.readArtistRecord(it) }
    }

    protected open fun readArtistCreditNameEntities(stream: InputStream, outputDirectory: Path) {
        readEntities(stream, outputDirectory, "artistCreditNames", true) { mapper.readArtistRecord(it) }
    }


    open fun readRecordingEntities(stream: InputStream, outputDirectory: Path) {
        readEntities(stream, outputDirectory, "recording") { mapper.readRecordingRecord(it) }
    }

    open fun readRecordingAliasEntities(stream: InputStream, outputDirectory: Path) {
        readEntities(stream, outputDirectory, "recordingAlias") { mapper.readRecordingAliasRecord(it) }
    }


    protected open fun <T : Entity> readEntities(stream: InputStream, outputDirectory: Path, entityName: String, writeToFile: Boolean = false, mapEntity: (CsvRecord) -> T?) {
        val entityDir = outputDirectory.resolve(entityName + "Entities").also { it.createDirectories() }
        val reader = csvReader(stream)
        reader.forEachIndexed { index, record ->
            mapEntity(record)?.also { entity ->
                if (writeToFile) {
                    entityDir.resolve("${entity.dbId}.json").writeBytes(serializer.serialize(entity))
                }
            }

            if (index % 5000 == 0 && index > 0) {
                log.info { "Read ${formatCount(index)} ${entityName}s" }
            }
        }
    }


    protected open fun csvReader(stream: InputStream) = CsvReaderBuilder.ofCsvRecord(stream)

    protected open fun readEntries(tar: TarArchiveInputStream, consumeEntry: (InputStream, String) -> Unit) = tar.use {
        var entry = tar.nextEntry
        while (entry != null) {
            if (!entry.isDirectory && entry.name.startsWith("mbdump/")) {
                val filename = entry.name.substringAfter("mbdump/")
                Stopwatch.logDuration("Read $filename") { consumeEntry(tar, filename) }
            }

            try {
                entry = tar.nextEntry
            } catch (e: Throwable) {
                log.error(e) { "Could not get next Tar entry." }
                entry = null
            }
        }
    }

    protected open fun assertTarStream(input: InputStream): TarArchiveInputStream {
        var stream = input
        // Increase buffer size to 8MB or 16MB to reduce I/O overhead
        val bufferSize = 8 * 1024 * 1024

        if (stream !is BZip2CompressorInputStream && stream !is TarArchiveInputStream) {
            stream = BZip2CompressorInputStream(BufferedInputStream(stream, bufferSize), true)
        }
        if (stream is BZip2CompressorInputStream) {
            // Wrap the decompressed stream in another buffer before TAR gets it
            // This ensures TarArchiveInputStream's header reading doesn't trigger
            // tiny decompression requests.
            stream = TarArchiveInputStream(BufferedInputStream(stream, bufferSize))
        }

        if (stream !is TarArchiveInputStream) {
            throw IllegalArgumentException("InputStream has to be TarArchiveInputStream, XZInputStream or FileInputStream")
        }

        return stream
    }


    protected open fun formatCount(count: Int): String =
        countFormatter.format(count)

}