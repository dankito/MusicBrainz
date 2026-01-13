package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.datetime.Instant

@Serializable
open class ReleaseGroupsSearchResponse(
    @SerialName("release-groups")
    val releaseGroups: List<ReleaseGroupSearchResponse>,
    val created: Instant,
    val count: Int,
    val offset: Int,
) {
    override fun toString() = "${releaseGroups.size} of $count release groups"
}