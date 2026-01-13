package net.dankito.music.musicbrainz.restapi

import net.codinux.kotlin.concurrent.collections.ConcurrentMap
import net.dankito.music.musicbrainz.restapi.dto.Artist
import net.dankito.music.musicbrainz.restapi.dto.ArtistType
import net.dankito.music.musicbrainz.restapi.dto.ArtistsSearchResponse
import net.dankito.music.musicbrainz.restapi.dto.Recording
import net.dankito.music.musicbrainz.restapi.dto.RecordingsSearchResponse
import net.dankito.music.musicbrainz.restapi.dto.Release
import net.dankito.music.musicbrainz.restapi.dto.ReleaseGroup
import net.dankito.music.musicbrainz.restapi.dto.ReleaseGroupSearchResponse
import net.dankito.music.musicbrainz.restapi.dto.ReleaseGroupsSearchResponse
import net.dankito.music.musicbrainz.restapi.dto.ReleasePrimaryType
import net.dankito.music.musicbrainz.restapi.dto.ReleaseSecondaryType
import net.dankito.music.musicbrainz.restapi.dto.ReleaseStatus
import net.dankito.music.musicbrainz.restapi.dto.ReleasesSearchResponse
import net.dankito.web.client.ClientErrorType
import net.dankito.web.client.KtorWebClient
import net.dankito.web.client.RequestParameters
import net.dankito.web.client.WebClient
import net.dankito.web.client.WebClientResult
import kotlin.reflect.KClass

open class MusicBrainzRestApiClient(
    protected val webClient: WebClient = KtorWebClient(
        defaultUserAgent = "MusicSearch/${ProjectVersion.VersionString} ( https://github.com/dankito/MusicBrainz )",
    )
) {

    companion object {
        const val LimitDefaultValue = 25
        const val OffsetDefaultValue = 0
    }


    constructor(userAgent: String) : this(KtorWebClient(defaultUserAgent = userAgent))


    protected val responseCache = ConcurrentMap<String, WebClientResult<*>>()


    open suspend fun searchArtist(artist: String, type: ArtistType? = null, countryCode: String? = null,
                                  limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue): WebClientResult<ArtistsSearchResponse> =
        request("artist", ArtistsSearchResponse::class, limit, offset,
            "artistaccent" to exact(artist), "type" to type?.name, "country" to countryCode)

    open suspend fun getArtistDetails(artistId: String): WebClientResult<Artist> =
        request("artist/$artistId", Artist::class,
            mapOf("inc" to "aliases+artist-rels+recording-rels+release-rels+work-rels+url-rels+instrument-rels+event-rels+artist-credits+aliases+annotation"))


    open suspend fun searchReleaseGroupsByFreeText(artistOrTitle: String, status: ReleaseStatus? = ReleaseStatus.Official,
                                                   type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                                   limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue): WebClientResult<ReleaseGroupsSearchResponse> =
        request("release-group", ReleaseGroupsSearchResponse::class, limit, offset,
            artistOrTitle, listOf("releasegroupaccent", "artist"),
                "status" to status?.apiValue, "primarytype" to type?.name, "secondarytype" to exact(secondaryType?.apiValue))

    open suspend fun searchReleaseGroupsByMetadata(title: String? = null, artist: String? = null, status: ReleaseStatus? = ReleaseStatus.Official,
                                                   type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                                   limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue): WebClientResult<ReleaseGroupsSearchResponse> =
        request("release-group", ReleaseGroupsSearchResponse::class, limit, offset,
            "releasegroupaccent" to exact(title), "artist" to exact(artist),
                "status" to status?.apiValue, "primarytype" to type?.name, "secondarytype" to exact(secondaryType?.apiValue))

    open suspend fun getReleaseGroupsOfArtist(artistId: String, status: ReleaseStatus? = ReleaseStatus.Official,
                                              type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                              limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue): WebClientResult<ReleaseGroupsSearchResponse> =
        request("release-group", ReleaseGroupsSearchResponse::class, limit, offset,
            "arid" to artistId, "status" to status?.apiValue, "primarytype" to type?.name,
            "secondarytype" to exact(secondaryType?.apiValue))

    open suspend fun getAllReleaseGroupsOfArtist(artistId: String, type: ReleasePrimaryType? = null,
                                                 secondaryType: ReleaseSecondaryType? = null): WebClientResult<List<ReleaseGroupSearchResponse>> {
        val releaseGroups = mutableListOf<ReleaseGroupSearchResponse>()
        val limit = 100
        var response = getReleaseGroupsOfArtist(artistId, type = type, secondaryType = secondaryType, limit = limit)

        while (response.successfulAndBodySet && response.body!!.releaseGroups.size == limit) {
            releaseGroups.addAll(response.body!!.releaseGroups)

            response = getReleaseGroupsOfArtist(artistId, type = type, secondaryType = secondaryType, limit = limit, offset = releaseGroups.size)
        }

        if (response.successfulAndBodySet) {
            releaseGroups.addAll(response.body!!.releaseGroups)
        }

        return response.copyWithBody(releaseGroups.sortedBy { it.firstReleaseDate })
    }

    open suspend fun getReleaseGroupDetails(releaseGroupId: String): WebClientResult<ReleaseGroup> =
        request("release-group/$releaseGroupId", ReleaseGroup::class,
            mapOf("inc" to "aliases+artist-rels+recording-rels+release-rels+work-rels+url-rels+instrument-rels+event-rels+artist-credits+releases+annotation"))


    open suspend fun searchReleasesByFreeText(artistOrTitle: String, status: ReleaseStatus? = ReleaseStatus.Official,
                                              type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                              /**
                                               * the 2-letter code (ISO 3166-1 alpha-2) for any country the release was released in
                                               */
                                              countryCode: String? = null,
                                              /**
                                               * the ISO 639-3 code for the release language
                                               */
                                              languageCode: String? = null,
                                              limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue
    ): WebClientResult<ReleasesSearchResponse> =
        request("release", ReleasesSearchResponse::class, limit, offset,
            artistOrTitle, listOf("artist", "releaseaccent"),
                "status" to status?.apiValue, "primarytype" to type?.name, "secondarytype" to exact(secondaryType?.apiValue),
                "country" to countryCode, "lang" to languageCode)

    open suspend fun searchReleasesByMetadata(title: String? = null, artist: String? = null, status: ReleaseStatus? = ReleaseStatus.Official,
                                              type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                              /**
                                     * the 2-letter code (ISO 3166-1 alpha-2) for any country the release was released in
                                     */
                                    countryCode: String? = null,
                                              /**
                                     * the ISO 639-3 code for the release language
                                     */
                                    languageCode: String? = null,
                                              limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue
    ): WebClientResult<ReleasesSearchResponse> =
        request("release", ReleasesSearchResponse::class, limit, offset,
            "releaseaccent" to exact(title), "artist" to exact(artist),
                "status" to status?.apiValue, "primarytype" to type?.name, "secondarytype" to exact(secondaryType?.apiValue),
                "country" to countryCode, "lang" to languageCode)

    open suspend fun getReleaseDetails(releaseId: String): WebClientResult<Release> =
        request("release/$releaseId", Release::class,
            mapOf("inc" to "recordings+aliases+artist-rels+recording-rels+release-rels+work-rels+url-rels+instrument-rels+event-rels+artist-credits+release-groups+labels+annotation"))


    open suspend fun searchRecordingsByMetadata(title: String? = null, artist: String? = null, status: ReleaseStatus? = ReleaseStatus.Official,
                                                type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                                limit: Int = 50, offset: Int = OffsetDefaultValue): WebClientResult<RecordingsSearchResponse> =
        request("recording", RecordingsSearchResponse::class, limit, offset,
            "recordingaccent" to exact(title), "artist" to exact(artist), "status" to status?.apiValue,
            "primarytype" to type?.name, "secondarytype" to exact(secondaryType?.apiValue))

    open suspend fun searchRecordingsByFreeText(titleOrArtist: String, status: ReleaseStatus? = ReleaseStatus.Official,
                                                type: ReleasePrimaryType? = null, secondaryType: ReleaseSecondaryType? = null,
                                                limit: Int = 50, offset: Int = OffsetDefaultValue): WebClientResult<RecordingsSearchResponse> =
        request("recording", RecordingsSearchResponse::class, limit, offset,
            titleOrArtist, listOf("artist", "recordingaccent"),
                    "status" to status?.apiValue, "primarytype" to type?.name, "secondarytype" to exact(secondaryType?.apiValue))

    open suspend fun getRecordingsThatContainTrack(trackId: String, status: ReleaseStatus? = ReleaseStatus.Official,
                                                   limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue): WebClientResult<RecordingsSearchResponse> =
        request("recording", RecordingsSearchResponse::class, limit, offset, "tid" to trackId, "status" to status?.apiValue)

    open suspend fun getAllRecordingsOfArtist(artistId: String, status: ReleaseStatus? = ReleaseStatus.Official,
                                              limit: Int = 50, offset: Int = OffsetDefaultValue): WebClientResult<RecordingsSearchResponse> =
        request("recording", RecordingsSearchResponse::class, limit, offset,
            "arid" to artistId, "status" to status?.apiValue)

    open suspend fun getRecordingByISRC(isrc: String, limit: Int = LimitDefaultValue, offset: Int = OffsetDefaultValue): WebClientResult<RecordingsSearchResponse> = // should actually contain only one search response
        request("recording", RecordingsSearchResponse::class, limit, offset, "isrc" to isrc)

    open suspend fun getRecordingDetails(recordingId: String): WebClientResult<Recording> =
        request("recording/$recordingId", Recording::class,
            mapOf("inc" to "artist-rels+recording-rels+release-rels+work-rels+url-rels+instrument-rels+event-rels+artist-credits+isrcs+releases+release-groups+annotation"))


    protected open suspend fun <T : Any> request(subPath: String, responseType: KClass<T>, limit: Int, offset: Int,
                                                 vararg parameters: Pair<String, String?>): WebClientResult<T> =
        request(subPath, responseType, queryParams(limit, offset, *parameters))

    protected open suspend fun <T : Any> request(subPath: String, responseType: KClass<T>, limit: Int, offset: Int,
                                                 multiFieldQuery: String, multiFieldQueryFieldNames: Collection<String>,
                                                 vararg parameters: Pair<String, String?>): WebClientResult<T> =
        request(subPath, responseType, queryParams(limit, offset, multiFieldQuery, multiFieldQueryFieldNames, *parameters))

    protected open suspend fun <T : Any> request(subPath: String, responseType: KClass<T>, queryParameters: Map<String, Any> = emptyMap(), countTries: Int = 0): WebClientResult<T> {
        val cacheKey = buildCacheKey(subPath, queryParameters)
        val cachedResponse = responseCache[cacheKey]

        return if (cachedResponse != null) {
            @Suppress("UNCHECKED_CAST")
            cachedResponse as WebClientResult<T>
        } else {
            webClient.get(RequestParameters("https://musicbrainz.org/ws/2/$subPath", responseType, queryParameters = queryParameters)).let {
                val isRetryableError = it.error != null && (it.statusCode == -1 || it.errorType in listOf(ClientErrorType.NetworkError, ClientErrorType.ServerError, ClientErrorType.Timeout))
                if (isRetryableError && countTries < 2) {
                    // delay(500)
                    request(subPath, responseType, queryParameters, countTries + 1)
                } else {
                    if (it.successful) {
                        responseCache[cacheKey] = it
                    }
                    it
                }
            }
        }
    }


    protected open fun buildCacheKey(subPath: String, queryParameters: Map<String, Any>): String =
        "$subPath?${queryParameters.entries.joinToString("&") { "${it.key}=${it.value}" }}"


    protected open fun queryParams(limit: Int, offset: Int, multiFieldQuery: String, multiFieldQueryFieldNames: Collection<String>,
                                   vararg parameters: Pair<String, String?>): Map<String, String> {
        val multiFieldQuery = buildMultiFieldQuery(multiFieldQueryFieldNames, multiFieldQuery)
        val otherQueryParams = buildQuery(*parameters)

        val query = if (otherQueryParams.isBlank()) multiFieldQuery
                    else multiFieldQuery + " AND " + otherQueryParams

        return queryParams(query, limit, offset)
    }

    protected open fun buildMultiFieldQuery(fieldNames: Collection<String>, query: String): String {
        val tokens = query.split(" ", " - ").map { it.trim() }.filter { it.isNotBlank() }

        return tokens.joinToString(" AND ", "(", ")") { token ->
            fieldNames.joinToString(" OR ", "(", ")") { field -> "$field:$token"}
        }
    }

    protected open fun queryParams(limit: Int, offset: Int, vararg parameters: Pair<String, String?>): Map<String, String> =
        queryParams(buildQuery(*parameters), limit, offset)

    protected open fun queryParams(query: String, limit: Int, offset: Int): Map<String, String> = buildMap {
        put("query", query)

        if (limit < 1) {
            throw IllegalArgumentException("Limit must be greater than zero.")
        }
        if (limit > 100) {
            throw IllegalArgumentException("Limit must be less than or equal to 100.")
        }
        if (limit != LimitDefaultValue) { // 25 is the default so we can omit it
            put("limit", limit.toString())
        }

        if (offset < 0) {
            throw IllegalArgumentException("Offset must be greater than or equal to zero.")
        }
        if (offset != OffsetDefaultValue) {
            put("offset", offset.toString())
        }
    }

    protected open fun buildQuery(vararg parameters: Pair<String, String?>): String =
        parameters.filter { it.second != null }.joinToString(" AND ") { (key, value) -> "$key:$value" }

    /**
     * If a term / [value] contains white spaces, the white space separated terms are interpreted by
     * Lucene as OR queries over all fields. Wrapping them in quotes prevents this, so that they are search exactly in the given field.
     */
    protected open fun exact(value: String?) =
        value?.let { "\"$value\"" }

}