package net.dankito.music.musicbrainz.db.dumpreader

import assertk.assertThat
import assertk.assertions.isGreaterThanOrEqualTo
import net.dankito.music.musicbrainz.db.dumpreader.test.CountingDeserializedDataConsumer
import net.dankito.music.musicbrainz.db.dumpreader.test.TestData
import kotlin.io.path.inputStream
import kotlin.test.Test

class DuckDbMusicBrainzDbDumpReaderTest {

    companion object {
        private val CoreDbDumpTarArchive = TestData.CoreDbDumpTarArchive

        private val OutputDirectory = TestData.OutputDirectory
    }

    private val underTest = DuckDbMusicBrainzDbDumpReader()


    @Test
    fun readCoreDbDump() {
        val consumer = CountingDeserializedDataConsumer()

        underTest.readCoreDbDump(CoreDbDumpTarArchive.inputStream(), OutputDirectory, consumer)

        assertThat(consumer.countArtists).isGreaterThanOrEqualTo(2_700_000L)
        assertThat(consumer.countReleases).isGreaterThanOrEqualTo(3_700_000L)
        assertThat(consumer.countRecordings).isGreaterThanOrEqualTo(34_500_000L)
    }

}