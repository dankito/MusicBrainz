package net.dankito.music.coverartarchive

import net.dankito.music.coverartarchive.model.CoverArtResponse
import net.dankito.web.client.ClientErrorType
import net.dankito.web.client.KtorWebClient
import net.dankito.web.client.WebClient
import net.dankito.web.client.WebClientResult
import net.dankito.web.client.get
import kotlin.collections.contains

open class CoverArtArchiveClient(
    protected val webClient: WebClient = KtorWebClient(defaultUserAgent = "")
) {

    companion object {
        const val BaseUrl = "https://coverartarchive.org"
    }


    constructor(userAgent: String) : this(KtorWebClient(defaultUserAgent = userAgent))


    /**
     * Fetches a JSON listing of available cover art for a MusicBrainz release.
     *
     * Responses
     * - 307 redirect to an index.json file, if there is a release with this [releaseId]. [Users of this client will receive directly a 200 then.]
     * - 400 if [releaseId] cannot be parsed as a valid UUID.
     * - 404 if there is no release with this [releaseId].
     * - 405 if the request method is not one of GET or HEAD. [Should never occur.]
     * - 406 if the server is unable to generate a response suitable to the Accept header. [Should never occur.]
     * - 503 if the user has exceeded their rate limit. [There are currently no rate limiting rules in place at http://coverartarchive.org.]
     */
    open suspend fun getCoverArtsForRelease(releaseId: String): WebClientResult<CoverArtResponse> =
        getCoverArtResponse("/release/$releaseId")

    /**
     * Fetches a JSON listing of available cover art for a MusicBrainz release group, as well as the url for the
     * specific release from which the art was sourced.
     *
     * Responses
     * - 200 if there is a release group with this [releaseGroupId] and it has cover art.
     * - 400 if [releaseGroupId] cannot be parsed as a valid UUID.
     * - 404 if either there is no release group with this [releaseGroupId], or the community have not chosen an image to represent the release group.
     * - 501 if the request method is not supported. [Should never occur.]
     * - 503 if the user has exceeded their rate limit. [There are currently no rate limiting rules in place at http://coverartarchive.org.]
     */
    open suspend fun getCoverArtsForReleaseGroup(releaseGroupId: String): WebClientResult<CoverArtResponse> =
        getCoverArtResponse("/release-group/$releaseGroupId")


    /**
     * Fetches the image that is most suitable to be called the "front" of a release. This is intentionally vague, and
     * users will help curate this data into something that is meaningful, but here you'll find the artwork that users
     * would most likely expect to see in:
     * - Digital shops when searching for the release
     * - Their portable media player
     * - The folder icon in their file browser, if supported
     * - What they would expect to find if they were looking for this release in a shop.
     *
     * Responses
     * - 307 if the community have decided upon a "front" image for this release. [Users of this client will receive directly a 200 then.]
     * - 400 if [releaseId] cannot be parsed as a valid UUID.
     * - 404 if there is either no release with this [releaseId], or the community have not chosen an image to represent the front of a release.
     * - 405 if the request method is not GET or HEAD. [Should never occur.]
     * - 503 if the user has exceeded their rate limit. [There are currently no rate limiting rules in place at http://coverartarchive.org.]
     */
    open suspend fun getReleaseFrontCover(releaseId: String): WebClientResult<ByteArray> =
        getCoverImage("/release/$releaseId/front")

    /**
     * Fetches the image that is most suitable to be called the "back" of a release. This is intentionally vague, and
     * users will help curate this data into something that is meaningful, but here you'll usually find artwork that includes:
     * - A tracklisting, barcode, and label
     * - What users would expect to find on the back cover if they were looking for this release in a shop.
     *
     * Responses
     * - 307 if the community have decided upon a "back" image for this release. [Users of this client will receive directly a 200 then.]
     * - 400 if [releaseId] cannot be parsed as a valid UUID.
     * - 404 if there is either no release with this [releaseId], or the community have not chosen an image to represent the back of a release.
     * - 405 if the request method is not GET or HEAD. [Should never occur.]
     * - 503 if the user has exceeded their rate limit. [There are currently no rate limiting rules in place at http://coverartarchive.org.]
     */
    open suspend fun getReleaseBackCover(releaseId: String): WebClientResult<ByteArray> =
        getCoverImage("/release/$releaseId/back")

    /**
     * Fetches the image that is most suitable to be called the "front" of a release group (or one of its thumbnails).
     * This is intentionally vague, and users will help curate this data into something that is meaningful, but here
     * you'll find the artwork that users would most likely expect to see in:
     * - Digital shops when searching for the release
     * - Their portable media player
     * - The folder icon in their file browser, if supported
     * - What they would expect to find if they were looking for this release in a shop.
     *
     * Responses
     * - 307 if the community have decided upon a "front" image for this release group. [Users of this client will receive directly a 200 then.]
     * - 400 if [releaseGroupId] cannot be parsed as a valid UUID.
     * - 404 if there is either no release with this [releaseGroupId], or the community have not chosen an image to represent the front of a release.
     * - 405 if the request method is not GET or HEAD. [Should never occur.]
     * - 503 if the user has exceeded their rate limit. [There are currently no rate limiting rules in place at http://coverartarchive.org.]
     */
    open suspend fun getReleaseGroupFrontCover(releaseGroupId: String): WebClientResult<ByteArray> =
        getCoverImage("/release-group/$releaseGroupId/front")


    // TODO: there are also:
    //   /release/{mbid}/{id}: Fetches a specific piece of artwork. The possible {id} values can be found by parsing the response of a /release/{mbid} request.
    //   /release/{mbid}/({id}|front|back)-(250|500|1200): Fetches a thumbnail for a specific piece of artwork. The possible {id} values can be found by parsing the response of a /release/{mbid} request. The current supported thumbnail sizes are 250px, 500px, and 1200px.
    //   /release-group/{mbid}/front[-(250|500|1200)]


    protected open suspend fun getCoverArtResponse(subPath: String, countTries: Int = 0): WebClientResult<CoverArtResponse> =
        webClient.get<CoverArtResponse>("$BaseUrl$subPath").let { response ->
            val isRetryableError = response.error != null && (response.statusCode == -1 || response.errorType in listOf(ClientErrorType.NetworkError, ClientErrorType.ServerError, ClientErrorType.Timeout))
            if (isRetryableError && countTries < 2) {
                // delay(500)
                getCoverArtResponse(subPath, countTries + 1)
            } else {
                response
            }
        }

    protected open suspend fun getCoverImage(subPath: String): WebClientResult<ByteArray> =
        webClient.get("$BaseUrl$subPath")

}