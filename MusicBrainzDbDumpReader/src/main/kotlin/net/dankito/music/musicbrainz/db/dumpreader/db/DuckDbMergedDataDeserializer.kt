package net.dankito.music.musicbrainz.db.dumpreader.db

import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.music.musicbrainz.db.dumpreader.model.Area
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import net.dankito.music.musicbrainz.db.dumpreader.serialization.DeserializedDataConsumer
import java.sql.Connection
import java.sql.Statement
import kotlin.collections.forEach

open class DuckDbMergedDataDeserializer(
    protected val consumer: DeserializedDataConsumer,
    protected val rowMapper: RowMapper = RowMapper(),
) : MergedDataListener {

    protected val log by logger()


    override fun mergedArtistData(connection: Connection, areas: Map<Long, Area>) {
        deserializeArtists(connection, areas)
    }

    protected open fun deserializeArtists(connection: Connection, areas: Map<Long, Area>) {
        connection.newStatement("Deserialize artists") { statement ->
            deserializeArtists(statement, areas).forEach { artist ->
                consumer.mergedArtist(artist)
            }
        }

        consumer.mergingArtistsDone()
    }

    protected open fun deserializeArtists(statement: Statement, areas: Map<Long, Area>): Iterator<Artist> {
        val resultSet = statement.executeQuery("SELECT * FROM artist")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapArtist(row, areas)
        }
    }


    override fun mergedReleaseData(connection: Connection) {
        Stopwatch.logDuration("Deserialize releases") { try {
            deserializeReleases(connection).forEach { release ->
                consumer.mergedRelease(release)
            }
        } catch (e: Throwable) {
            log.error(e) { "Error during release data deserialization" }

        } }

        consumer.mergingReleasesDone()
    }

    protected open fun deserializeReleases(connection: Connection): Iterator<Release> {
        // 1. Stream releases ordered by ID
        val releaseStmt = connection.createStatement()
        val releaseRs = releaseStmt.executeQuery("SELECT * FROM merged_release_groups ORDER BY primary_release_id")
        val releaseIterator = ResultSetIterator(releaseRs) { rowMapper.mapRelease(it) }

        // 2. Stream media ordered by Release ID
        val mediaStmt = connection.createStatement()
        val mediaRs = mediaStmt.executeQuery("SELECT release, media FROM aggregated_media ORDER BY release")
        val mediaIterator = PeekingIterator(ResultSetIterator(mediaRs) {
            // We add a new helper to RowMapper to map just the Media list from a row
            it.getLong("release") to rowMapper.mapMedia(it)
        })

        return object : Iterator<Release> {
            override fun hasNext() = releaseIterator.hasNext()

            override fun next(): Release {
                // get the db id of the primary release as Long, which isn't on Release object, to be able to compare it with medium's release id
                val dbId = releaseRs.getLong("primary_release_id")

                val release = releaseIterator.next()

                // fixed a previous bug that there were media records that didn't have a matching entry merged_release_groups table. Shouldn't be needed anymore
                while (mediaIterator.hasNext() && (mediaIterator.peek()?.first ?: Long.MAX_VALUE) < dbId) {
                    mediaIterator.next() // Advance and discard
                }

                if (mediaIterator.hasNext() && mediaIterator.peek()?.first == dbId) {
                    val (_, media) = mediaIterator.next()
                    // Use copy() or a setter to attach the media
                    return release.copy(media = media)
                }

                return release
            }
        }
    }


    override fun mergedRecordingData(connection: Connection) {
        connection.newStatement("Deserialize recording data") { statement -> deserializeRecordings(statement).forEach { recording ->
            consumer.mergedRecording(recording)
        } }

        consumer.mergingRecordingsDone()
    }

    protected open fun deserializeRecordings(statement: Statement): Iterator<Recording> {
        val resultSet = statement.executeQuery("SELECT * FROM merged_recordings")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapRecording(row)
        }
    }

}