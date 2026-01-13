package net.dankito.music.musicbrainz.restapi

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isNotEmpty
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import assertk.assertions.startsWith
import kotlinx.coroutines.test.runTest
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.dto.AreaType
import net.dankito.music.musicbrainz.restapi.dto.ArtistType
import net.dankito.music.musicbrainz.restapi.dto.ReleasePrimaryType
import net.dankito.music.musicbrainz.restapi.dto.ReleaseStatus
import kotlin.test.Test

class MusicBrainzRestApiClientTest {

    companion object {
        private const val DavidBowieArtistId = "5441c29d-3602-4898-b1a1-b77fa23b8e50"

        private const val DavidBowieModernLoveRecordingId = "f59e5f40-2467-450e-9936-0b55776ab212"

        private const val DavidBowieLetsDanceReleaseGroupId = "75c2bddf-1799-3eda-b6b3-a0cf5189d8ed"

        private const val DavidBowieLetsDanceReleaseId = "a9102496-59fa-39a1-9fbc-bcc1332211e3"
    }


    private val underTest = MusicBrainzRestApiClient()


    @Test
    fun searchArtist_Radiohead() = runTest {
        val result = underTest.searchArtist("Radiohead")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isEqualTo(5)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.artists).hasSize(5)

        val radioHead = response.artists.first()
        assertThat(radioHead.name).isEqualTo("Radiohead")
        assertThat(radioHead.sortName).isEqualTo("Radiohead")
        assertThat(radioHead.id).isEqualTo("a74b1b7f-71a5-4011-9441-d0b5e4122711")
        assertThat(radioHead.disambiguation).isNull()
        assertThat(radioHead.annotation).isNull()

        assertThat(radioHead.score).isEqualTo(100)
        assertThat(radioHead.type).isEqualTo(ArtistType.Group)
        assertThat(radioHead.gender).isNull()
        assertThat(radioHead.lifeSpan?.begin).isEqualTo(LocalDate(1991, 1, 1))

        assertThat(radioHead.country).isEqualTo("GB")
        assertThat(radioHead.beginArea?.name).isEqualTo("Abingdon-on-Thames")
        assertThat(radioHead.beginArea?.type).isEqualTo(AreaType.City)
        assertThat(radioHead.area?.name).isEqualTo("United Kingdom")
        assertThat(radioHead.area?.type).isEqualTo(AreaType.Country)

        assertThat(radioHead.isnis).hasSize(1)
        assertThat(radioHead.isnis).containsExactly("0000000115475162")

        assertThat(radioHead.aliases).hasSize(5)
        assertThat(radioHead.tags).hasSize(41)
    }

    @Test
    fun searchArtist_Coldplay() = runTest {
        val result = underTest.searchArtist("Coldplay")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isEqualTo(2)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.artists).hasSize(2)

        val coldPlay = response.artists.first()
        assertThat(coldPlay.name).isEqualTo("Coldplay")
        assertThat(coldPlay.sortName).isEqualTo("Coldplay")
        assertThat(coldPlay.id).isEqualTo("cc197bad-dc9c-440d-a5b5-d52ba2e14234")
        assertThat(coldPlay.disambiguation).isNull()
        assertThat(coldPlay.annotation).isNull()

        assertThat(coldPlay.score).isEqualTo(100)
        assertThat(coldPlay.type).isEqualTo(ArtistType.Group)
        assertThat(coldPlay.gender).isNull()
        assertThat(coldPlay.lifeSpan?.begin).isEqualTo(LocalDate(1996, 9, 1))

        assertThat(coldPlay.country).isEqualTo("GB")
        assertThat(coldPlay.beginArea?.name).isEqualTo("London")
        assertThat(coldPlay.beginArea?.type).isEqualTo(AreaType.City)
        assertThat(coldPlay.area?.name).isEqualTo("United Kingdom")
        assertThat(coldPlay.area?.type).isEqualTo(AreaType.Country)

        assertThat(coldPlay.isnis).hasSize(1)
        assertThat(coldPlay.isnis).containsExactly("000000011551394X")

        assertThat(coldPlay.aliases).hasSize(5)
        assertThat(coldPlay.tags).hasSize(22)
    }

    @Test
    fun getArtistDetailsForDavidBowie() = runTest {
        val result = underTest.getArtistDetails("5441c29d-3602-4898-b1a1-b77fa23b8e50")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val artist = result.body!!
        assertThat(artist.name).isEqualTo("David Bowie")
        assertThat(artist.type).isEqualTo(ArtistType.Person)
        assertThat(artist.country).isEqualTo("GB")
        assertThat(artist.lifeSpan?.end).isEqualTo(LocalDate(2016, 1, 10))

        assertThat(artist.relations.size).isGreaterThanOrEqualTo(4_000)
        assertThat(artist.aliases.size).isGreaterThanOrEqualTo(13)
    }


    @Test
    fun searchReleaseGroupsByMetadata_Radiohead() = runTest {
        val result = underTest.searchReleaseGroupsByMetadata(artist = "Radiohead")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isGreaterThanOrEqualTo(102)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.releaseGroups).hasSize(25)

        // the order is unpredictable
        response.releaseGroups.forEach { releaseGroup ->
            assertThat(releaseGroup.score).isEqualTo(100)
            assertThat(releaseGroup.releases.any { it.status == ReleaseStatus.Official }).isTrue()
        }
    }

    @Test
    fun searchReleaseGroupsByMetadata_Albums_Radiohead() = runTest {
        val result = underTest.searchReleaseGroupsByMetadata(type = ReleasePrimaryType.Album, artist = "Radiohead")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isGreaterThanOrEqualTo(25)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.releaseGroups).hasSize(25)

        // the order is unpredictable
        response.releaseGroups.forEach { releaseGroup ->
            assertThat(releaseGroup.primaryType).isEqualTo(ReleasePrimaryType.Album)
            assertThat(releaseGroup.releases.any { it.status == ReleaseStatus.Official }).isTrue()
        }
    }

    @Test
    fun searchReleaseGroupsByFreeText_Albums_MorcheebaBigCalm() = runTest {
        val result = underTest.searchReleaseGroupsByFreeText(artistOrTitle = "morcheeba calm", type = ReleasePrimaryType.Album)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isEqualTo(2)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.releaseGroups).hasSize(2)

        response.releaseGroups.forEach { releaseGroup ->
            assertThat(releaseGroup.artistCredits).hasSize(1)
            assertThat(releaseGroup.artistCredits.first().name).isEqualTo("Morcheeba")
            assertThat(releaseGroup.title).startsWith("Big Calm")
        }
    }

    @Test
    fun getAllReleaseGroupsOfArtist_DavidBowie_Albums() = runTest {
        val result = underTest.getAllReleaseGroupsOfArtist(DavidBowieArtistId, type = ReleasePrimaryType.Album)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.size).isGreaterThanOrEqualTo(20)
    }

    @Test
    fun getReleaseGroupDetails_DavidBowie_LetsDance() = runTest {
        val result = underTest.getReleaseGroupDetails(DavidBowieLetsDanceReleaseGroupId)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.primaryType).isEqualTo(ReleasePrimaryType.Album)
        assertThat(response.title).isEqualTo("Let’s Dance")
        assertThat(response.artistCredits).hasSize(1)
        assertThat(response.artistCredits.first().name).isEqualTo("David Bowie")
        assertThat(response.firstReleaseDate).isEqualTo(LocalDate(1983, 3, 1))
        assertThat(response.releases.size).isEqualTo(25)
        assertThat(response.relations.size).isGreaterThanOrEqualTo(9)
    }


    @Test
    fun searchReleasesByMetadata_Albums_Radiohead() = runTest {
        val result = underTest.searchReleasesByMetadata(type = ReleasePrimaryType.Album, artist = "Radiohead")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isGreaterThanOrEqualTo(272)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.releases).hasSize(25)

        // the order is unpredictable
        response.releases.forEach { release ->
            assertThat(release.status).isEqualTo(ReleaseStatus.Official)
            assertThat(release.artistCredits.first().name).isEqualTo("Radiohead")
        }
    }

    @Test
    fun searchReleasesByFreeText_Albums_BigCalmMorcheeba() = runTest {
        val result = underTest.searchReleasesByFreeText(artistOrTitle = "big calm morcheeba", type = ReleasePrimaryType.Album)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isEqualTo(10)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.releases).hasSize(10)

        response.releases.forEach { release ->
            assertThat(release.artistCredits).hasSize(1)
            assertThat(release.artistCredits.first().name).isEqualTo("Morcheeba")
            assertThat(release.title).startsWith("Big Calm")
        }
    }

    @Test
    fun getReleaseDetails_DavidBowie_LetsDance() = runTest {
        val result = underTest.getReleaseDetails(DavidBowieLetsDanceReleaseId)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.status).isEqualTo(ReleaseStatus.Official)
        assertThat(response.title).isEqualTo("Let’s Dance")
        assertThat(response.artistCredits).hasSize(1)
        assertThat(response.artistCredits.first().name).isEqualTo("David Bowie")
        assertThat(response.releaseGroup).isNotNull()
        assertThat(response.coverArtArchive).isNotNull()
        assertThat(response.relations.size).isGreaterThanOrEqualTo(4)
    }


    @Test
    fun searchRecordingsByMetadata_Albums_Radiohead() = runTest {
        val result = underTest.searchRecordingsByMetadata(type = ReleasePrimaryType.Album, artist = "Radiohead")

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isGreaterThanOrEqualTo(852)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.recordings).hasSize(50)

        // the order is unpredictable
        response.recordings.forEach { recording ->
            assertThat(recording.score).isEqualTo(100)
            assertThat(recording.artistCredits.first().name).isEqualTo("Radiohead")
        }
    }

    @Test
    fun searchRecordingsByFreeText_Girl() = runTest {
        val result = underTest.searchRecordingsByFreeText(titleOrArtist = "girl", type = ReleasePrimaryType.Single)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isGreaterThanOrEqualTo(852)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.recordings).hasSize(50)
    }

    @Test
    fun searchRecordingsByFreeText_DavidBowieModern() = runTest { // should yield the same result as when searching for "modern love bowie"
        val result = underTest.searchRecordingsByFreeText(titleOrArtist = "david bowie modern", type = ReleasePrimaryType.Single)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isEqualTo(5)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.recordings).hasSize(5)

        val davidBowieModernLove = response.recordings.filter { it.artist != "Biffy Clyro" } // filter Biffy Clyro cover
        assertThat(davidBowieModernLove).hasSize(4)
        davidBowieModernLove.forEach { recording ->
            assertThat(recording.artist).isEqualTo("David Bowie")
            assertThat(recording.title).isEqualTo("Modern Love")
        }
    }

    @Test
    fun searchRecordingsByFreeText_ModernLoveBowie() = runTest { // should yield the same result as when searching for "david bowie modern"
        val result = underTest.searchRecordingsByFreeText(titleOrArtist = "modern love bowie", type = ReleasePrimaryType.Single)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.count).isEqualTo(5)
        assertThat(response.offset).isEqualTo(0)
        assertThat(response.recordings).hasSize(5)

        val davidBowieModernLove = response.recordings.filter { it.artist != "Biffy Clyro" } // filter Biffy Clyro cover
        assertThat(davidBowieModernLove).hasSize(4)
        davidBowieModernLove.forEach { recording ->
            assertThat(recording.artist).isEqualTo("David Bowie")
            assertThat(recording.title).isEqualTo("Modern Love")
        }
    }

    @Test
    fun getRecordingDetails_DavidBowieModernLove() = runTest {
        val result = underTest.getRecordingDetails(DavidBowieModernLoveRecordingId)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()

        val response = result.body!!
        assertThat(response.title).isEqualTo("Modern Love")
        assertThat(response.artistCredits).hasSize(1)
        assertThat(response.artistCredits.first().name).isEqualTo("David Bowie")
        assertThat(response.isrcs).isNotEmpty()
        assertThat(response.releases.size).isEqualTo(25)
        assertThat(response.relations.size).isGreaterThanOrEqualTo(23)
    }

}