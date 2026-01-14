package net.dankito.music.musicbrainz.db.dumpreader.db

import assertk.assertThat
import assertk.assertions.isGreaterThanOrEqualTo
import net.dankito.music.musicbrainz.db.dumpreader.serialization.SizeDelimitedProtobufDeserializedDataConsumer
import net.dankito.music.musicbrainz.db.dumpreader.test.CountingDeserializedDataConsumerWrapper
import net.dankito.music.musicbrainz.db.dumpreader.test.TestData
import java.io.Closeable
import java.sql.DriverManager
import kotlin.io.path.absolutePathString
import kotlin.test.AfterTest
import kotlin.test.Test

class DuckDbDataMergerTest {

    companion object {
        private val OutputDirectory = TestData.OutputDirectory
    }


    private val actualConsumer = SizeDelimitedProtobufDeserializedDataConsumer(OutputDirectory)

    private val consumer = CountingDeserializedDataConsumerWrapper(actualConsumer)

    private val connection = DriverManager.getConnection("jdbc:duckdb:${OutputDirectory.absolutePathString()}/musicbrainz_local.db")

    private val underTest = DuckDbDataMerger()


    @AfterTest
    fun cleanUp() {
        (consumer as? Closeable)?.close()
        connection.close()
    }



    @Test
    fun mergeArtistData() {
        underTest.mergeDataForCopiedTable("iso_3166_3", connection, consumer)

        assertThat(consumer.countArtists).isGreaterThanOrEqualTo(2_700_000L)
    }

    @Test
    fun mergeReleasesData() {
        underTest.mergeDataForCopiedTable("track", connection, consumer)

        assertThat(consumer.countReleases).isGreaterThanOrEqualTo(3_700_000L)
    }

    @Test
    fun mergeRecordingsData() {
        underTest.mergeDataForCopiedTable("track", connection, consumer)

        assertThat(consumer.countRecordings).isGreaterThanOrEqualTo(34_500_000L)
    }

}