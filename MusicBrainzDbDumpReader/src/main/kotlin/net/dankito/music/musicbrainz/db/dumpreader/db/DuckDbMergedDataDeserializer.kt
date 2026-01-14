package net.dankito.music.musicbrainz.db.dumpreader.db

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
        connection.newStatement("Deserialize releases") { readStatement ->
            deserializeReleases(readStatement).forEach { release ->
                consumer.mergedRelease(release)
            }
        }

        consumer.mergingReleasesDone()
    }

    protected open fun deserializeReleases(statement: Statement): Iterator<Release> {
        val resultSet = statement.executeQuery("SELECT * FROM merged_release_groups")

        return ResultSetIterator(resultSet) { row ->
            rowMapper.mapRelease(row)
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