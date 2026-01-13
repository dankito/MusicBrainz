package net.dankito.music.musicbrainz.restapi

import net.dankito.music.musicbrainz.restapi.covers.CoverArtClient
import net.dankito.music.musicbrainz.restapi.covers.CoverSize
import net.dankito.music.musicbrainz.restapi.dto.Release
import net.dankito.music.musicbrainz.restapi.dto.ReleaseStatus

open class MusicBrainzService {

    companion object {
        var Default: MusicBrainzService = MusicBrainzService()
    }

    protected val coverArtClient = CoverArtClient()


    open suspend fun getCoverPreviewForRelease(releaseId: String) =
        coverArtClient.getCoverForRelease(releaseId, CoverSize.Preview)

    open suspend fun getCoverPreviewForReleaseGroup(releaseGroupId: String) =
        coverArtClient.getCoverForReleaseGroup(releaseGroupId, CoverSize.Preview)

    open suspend fun getCoverForRelease(releaseId: String) =
        coverArtClient.getCoverForRelease(releaseId, CoverSize.Full)


    open fun determinePrimaryRelease(releases: List<Release>): Release? {
        val officialReleases = releases.filter { it.status == ReleaseStatus.Official }

        return if (officialReleases.isEmpty()) {
            null
        } else {
            // TODO: implement algorithm in docs/Find main Release of a ReleaseGroup.md
            val byReleaseDate = releases.filter { it.date != null }.groupBy { it.date!! }
            val earliestReleaseDate = byReleaseDate.keys.minOrNull()
            val earliestReleases = byReleaseDate[earliestReleaseDate]
            if (earliestReleases == null) {
                determinePrimaryReleaseOfMinReleaseDate(officialReleases)
            } else if (earliestReleases.size == 1) {
                earliestReleases.first()
            } else {
                determinePrimaryReleaseOfMinReleaseDate(officialReleases)
            }
        }
    }


    protected open fun determinePrimaryReleaseOfMinReleaseDate(releasesOfMinDate: List<Release>): Release? =
        releasesOfMinDate.firstOrNull { it.country == "XW" } // prefers worldwide releases
            ?: releasesOfMinDate.firstOrNull { it.country != null && it.country == it.artistCredits.firstOrNull()?.artist?.country }
            ?: releasesOfMinDate.firstOrNull { it.packaging == "Jewel Case" } // CD releases
            ?: releasesOfMinDate.firstOrNull()
}