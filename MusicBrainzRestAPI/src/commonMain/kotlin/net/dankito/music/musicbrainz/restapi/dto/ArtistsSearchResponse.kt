package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.datetime.Instant

@Serializable
data class ArtistsSearchResponse(
    val artists: List<ArtistSearchResponse> = emptyList(),
    val created: Instant,
    val count: Int,
    val offset: Int,
) {
    override fun toString() = "${artists.size} of $count artists"
}