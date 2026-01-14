package net.dankito.music.musicbrainz.db.dumpreader

import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.music.musicbrainz.db.dumpreader.db.DatabaseTableCreator
import net.dankito.music.musicbrainz.db.dumpreader.db.DuckDbDataMerger
import net.dankito.music.musicbrainz.db.dumpreader.db.DuckDbMergedDataDeserializer
import net.dankito.music.musicbrainz.db.dumpreader.db.MergedDataListener
import net.dankito.music.musicbrainz.db.dumpreader.serialization.DeserializedDataConsumer
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import java.io.BufferedInputStream
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.Statement
import kotlin.concurrent.thread
import kotlin.io.path.absolutePathString
import kotlin.io.path.deleteIfExists
import kotlin.io.path.outputStream

open class DuckDbMusicBrainzDbDumpReader(
    protected val tableCreator: DatabaseTableCreator = DatabaseTableCreator(),
    protected val dataMerger: DuckDbDataMerger = DuckDbDataMerger(),
) {

    companion object {
        // The key is: quote='', escape='', auto_detect=false and null='\N'
        private const val copyOptions = "(DELIMITER '\t', QUOTE '', ESCAPE '', HEADER FALSE, AUTO_DETECT FALSE, NULL '\\N', NULL_PADDING TRUE)"

        private val tablesToCopy = setOf(
            "area", "iso_3166_1", "iso_3166_2", "iso_3166_3", "language",
            "artist", "artist_credit", "artist_credit_name", "artist_alias", "isrc",

            "release_group", "release_group_alias", "release_group_secondary_type_join",
            "release", "release_country", "release_unknown_country",

            "recording", "recording_alias",
            "medium", "track",

            "url",
            "work",
        )
    }


    protected val log by logger()


    open fun readCoreDbDump(coreDbDump: InputStream, outputDirectory: Path, consumer: DeserializedDataConsumer) {
        val connection = DriverManager.getConnection("jdbc:duckdb:${outputDirectory.absolutePathString()}/musicbrainz_local.db")
        val listener = DuckDbMergedDataDeserializer(consumer)

        connection.createStatement().use { stmt ->
            // 1. Create the tables (Simplified for DuckDB compatibility)
            createTables(stmt)


            // 2. Load the data using COPY with explicit settings
            readEntries(assertTarStream(coreDbDump)) { stream, entry ->
                if (entry in tablesToCopy) {
                    copyToTable(stmt, entry, stream)

                    // 3. Join the data for artists, recordings and releases async when all their required tables are copied
                    mergeDataForCopiedTable(entry, connection, listener)
                }
            }

            // TODO: also evaluate firstReleaseDate (,trackCount) from release_group_meta and
            //  cover_art_presence and amazonAsin from release_meta? But are both in mbdump-derived.tar.bzip2
        }
    }

    protected open fun mergeDataForCopiedTable(copiedTable: String, connection: Connection, listener: MergedDataListener) =
        dataMerger.mergeDataForCopiedTable(copiedTable, connection, listener)


    protected open fun copyToTable(stmt: Statement, tableName: String, stream: InputStream) {
        // 1. Create a unique temporary pipe file
        val pipeFile = Files.createTempFile("mb_pipe_$tableName", ".pipe")
        pipeFile.deleteIfExists() // Delete the file so we can replace it with a pipe

        // Create the named pipe using the Unix 'mkfifo' command // TODO: this is not platform independent, on Windows write to file instead
        ProcessBuilder("mkfifo", pipeFile.absolutePathString()).start().waitFor()

        try {
            // 2. Start a background thread to "feed" the pipe
            // This MUST be a separate thread because writing to a pipe blocks
            // until someone (DuckDB) starts reading it.
            thread(start = true, name = "PipeFeeder-$tableName") {
                pipeFile.outputStream().use { output ->
                    stream.copyTo(output)
                }
            }

            // 3. Tell DuckDB to read from the pipe
            // DuckDB sees this as a normal file, but it's reading directly from your stream!
            stmt.execute("COPY $tableName FROM '${pipeFile.absolutePathString()}' $copyOptions")
        } finally {
            // 4. Clean up
            pipeFile.deleteIfExists()
        }
    }

    protected open fun createTables(statement: Statement) =
        tableCreator.createTables(statement)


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
        if (stream !is BZip2CompressorInputStream && stream !is TarArchiveInputStream) {
            stream = BZip2CompressorInputStream(BufferedInputStream(stream))
        }
        if (stream is BZip2CompressorInputStream) {
            // Wrap the decompressed stream in another buffer before TAR gets it
            // This ensures TarArchiveInputStream's header reading doesn't trigger
            // tiny decompression requests.
            stream = TarArchiveInputStream(BufferedInputStream(stream))
        }

        if (stream !is TarArchiveInputStream) {
            throw IllegalArgumentException("InputStream has to be TarArchiveInputStream, XZInputStream or FileInputStream")
        }

        return stream
    }

}