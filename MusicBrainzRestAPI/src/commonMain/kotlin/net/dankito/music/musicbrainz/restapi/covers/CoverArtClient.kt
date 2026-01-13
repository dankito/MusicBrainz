package net.dankito.music.musicbrainz.restapi.covers

import net.codinux.log.logger
import net.dankito.music.coverartarchive.CoverArtArchiveClient
import net.dankito.music.coverartarchive.model.CoverArtResponse
import net.dankito.music.musicbrainz.restapi.SimpleCache
import net.dankito.web.client.WebClientResult

open class CoverArtClient {

    class DoNotCacheResponse : RuntimeException()


    protected val client = CoverArtArchiveClient()

    protected val responseCache = SimpleCache<String, CoverArtResponse?>(1_000)

    protected val log by logger()


    suspend fun getCoverForRelease(releaseId: String, size: CoverSize): String? = try {
        val coverArt = responseCache.getOrPutAsync(releaseId) {
            val result = client.getCoverArtsForRelease(releaseId)
            mapResponseToCacheableValue(result)
        }

        getImageUrl(coverArt, size)
    } catch (e: Throwable) {
        if (e !is DoNotCacheResponse) {
            log.error(e) { "Fetching cover art for Release '$releaseId' failed." }
        }
        null
    }

    suspend fun getCoverForReleaseGroup(releaseGroupId: String, size: CoverSize): String? = try {
        val coverArt = responseCache.getOrPutAsync(releaseGroupId) {
            val result = client.getCoverArtsForReleaseGroup(releaseGroupId)
            mapResponseToCacheableValue(result)
        }

        getImageUrl(coverArt, size)
    } catch (e: Throwable) {
        if (e !is DoNotCacheResponse) {
            log.error(e) { "Fetching cover art for ReleaseGroup '$releaseGroupId' failed." }
        }
        null
    }



    protected open fun mapResponseToCacheableValue(result: WebClientResult<CoverArtResponse>): CoverArtResponse? =
        if (result.successfulAndBodySet) {
            result.body
        } else if (result.responseDetails?.isClientErrorResponse == true) { // then there is no cover art for this release
            null
        } else { // some other error occurred like a network or server error -> retry on next attempt, don't cache result
            throw DoNotCacheResponse()
        }

    protected fun getImageUrl(response: CoverArtResponse?, size: CoverSize): String? = response?.let {
        val frontImage = response.images.firstOrNull { it.front && (if (size == CoverSize.Preview) it.smallImageUrl != null else it.fullImageUrl != null) }
        if (size == CoverSize.Preview) {
            frontImage?.smallImageUrl
        } else {
            frontImage?.fullImageUrl
        }
    }

}