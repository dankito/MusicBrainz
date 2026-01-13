package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.extensions.artistName

@Serializable
data class Track(
    val id: String,
    /**
     * MusicBrainz follows the "Title as on Cover" rule for tracks. If a CD back cover misspells a song title, the
     * track.name will store the misspelling, but it will still point to the recording.id which has the correct
     * recording.name.
     */
    val title: String,

    val number: String? = null,
    val position: Int? = null,
    val length: Int? = null,

    val recording: Recording? = null,
    @SerialName("artist-credit")
    val artistCredits: List<ArtistCredit> = emptyList(),
) {
    override fun toString() = "${number?.let { "$it " } ?: ""}${artistCredits.artistName} - $title"
}