package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ArtistCredit(
    val name: String,
    /**
     * How the artists of this recording are related to each other. A string like:
     * - " feat. "
     * - " & "
     */
    @SerialName("joinphrase")
    val joinPhrase: String? = null,
    val artist: Artist,
) {
    override fun toString() = name
}