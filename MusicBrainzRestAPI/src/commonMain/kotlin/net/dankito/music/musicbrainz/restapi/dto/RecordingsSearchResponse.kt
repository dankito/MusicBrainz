package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.datetime.Instant

@Serializable
open class RecordingsSearchResponse(
    val recordings: List<RecordingSearchResponse>,
    val created: Instant,
    val count: Int,
    val offset: Int,
) {
    override fun toString() = "${recordings.size} of $count recordings"
}