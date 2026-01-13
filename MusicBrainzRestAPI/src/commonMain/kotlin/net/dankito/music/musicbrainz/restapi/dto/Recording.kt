package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Recording(
    val id: String,

    val title: String,

    @SerialName("length")
    val lengthInMillis: Int? = null,

    @SerialName("artist-credit-id")
    val artistCreditId: String? = null,
    @SerialName("artist-credit")
    val artistCredits: List<ArtistCredit> = emptyList(),

    val releases: List<Release> = emptyList(),

    /**
     * The [International Standard Recording Code](https://musicbrainz.org/doc/ISRC) assigned to the recording.
     */
    val isrcs: List<String> = emptyList(),
    @SerialName("video")
    val isVideo: Boolean? = null,

    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val annotation: String? = null,

    val relations: List<Relation> = emptyList(),

    val rating: Rating? = null,
) {
    override fun toString() = title
}