package net.dankito.music.musicbrainz.restapi

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.dto.Artist
import net.dankito.music.musicbrainz.restapi.dto.ArtistCredit
import net.dankito.music.musicbrainz.restapi.dto.Release
import net.dankito.music.musicbrainz.restapi.dto.ReleaseStatus
import kotlin.test.Test

class MusicBrainzServiceTest {

    private val underTest = MusicBrainzService()


    @Test
    fun determinePrimaryRelease_NoOfficialRelease() {
        val result = underTest.determinePrimaryRelease(ReleaseStatus.entries.filter { it != ReleaseStatus.Official }
            .map { release(null, status = it) })

        assertThat(result).isNull()
    }


    @Test
    fun determinePrimaryRelease_NoReleaseWithReleaseDate() {
        val result = underTest.determinePrimaryRelease(listOf(
            release(null),
            release(null)
        ))

        assertThat(result).isNotNull()
    }

    @Test
    fun determinePrimaryRelease_SameReleaseDate_WorldwideReleaseIsPreferred() {
        val result = underTest.determinePrimaryRelease(listOf(
            release(null, "US"),
            release(null, "XW")
        ))

        assertThat(result).isNotNull()
        assertThat(result!!.country).isEqualTo("XW")
    }


    private fun release(date: LocalDate?, country: String? = null, artists: List<ArtistCredit> = listOf(artist("")),
                        firstReleaseDate: LocalDate? = null, status: ReleaseStatus = ReleaseStatus.Official) =
        Release("", "", null, status, null, artists, country, null, date, firstReleaseDate)

    private fun artist(name: String, joinPhrase: String? = null) = ArtistCredit(name, joinPhrase,
        Artist("", name))

}