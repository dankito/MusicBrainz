package net.dankito.music.musicbrainz.db.dumpreader.serialization

import assertk.assertThat
import assertk.assertions.isGreaterThanOrEqualTo
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import net.dankito.music.musicbrainz.db.dumpreader.test.TestData
import java.util.concurrent.atomic.AtomicLong
import kotlin.test.Test

class SizeDelimitedProtobufFileDeserializerTest {

    companion object {
        private val OutputDirectory = TestData.OutputDirectory
    }


    private val underTest = SizeDelimitedProtobufFileDeserializer()


    @Test
    fun deserializeArtistsFile() {
        val countArtists = AtomicLong(0)

        underTest.deserialize<Artist>(OutputDirectory.resolve("artists.bin")) { artist ->
            countArtists.incrementAndGet()
        }

        assertThat(countArtists.get()).isGreaterThanOrEqualTo(2_700_000)
    }

    @Test
    fun deserializeReleasesFile() {
        val countReleases = AtomicLong(0)

        underTest.deserialize<Release>(OutputDirectory.resolve("releases.bin")) { release ->
            countReleases.incrementAndGet()
        }

        assertThat(countReleases.get()).isGreaterThanOrEqualTo(3_700_000)
    }

    @Test
    fun deserializeRecordingsFile() {
        val countRecordings = AtomicLong(0)

        underTest.deserialize<Recording>(OutputDirectory.resolve("recordings.bin")) { recording ->
            countRecordings.incrementAndGet()
        }

        assertThat(countRecordings.get()).isGreaterThanOrEqualTo(34_500_000)
    }

}