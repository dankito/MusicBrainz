package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.datetime.Instant

@Serializable
open class ReleasesSearchResponse(
    val releases: List<ReleaseSearchResponse>,
    val created: Instant,
    val count: Int,
    val offset: Int,
) {
    override fun toString() = "${releases.size} of $count releases"
}