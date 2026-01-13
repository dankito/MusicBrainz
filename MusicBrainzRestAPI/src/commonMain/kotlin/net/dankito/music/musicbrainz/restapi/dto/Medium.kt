package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Medium(
    val id: String,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val title: String? = null,
    @SerialName("format-id")
    val formatId: String? = null,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val format: String? = null,

    @SerialName("disc-count")
    val discCount: Int? = null,
    @SerialName("track-count")
    val trackCount: Int? = null,
    @SerialName("track-offset")
    val trackOffset: Int? = null,
    val tracks: List<Track> = emptyList(),
    /**
     * This is the ordinal number of the medium within a release.
     * For example, if a release is a 2-CD set, the first CD has position: 1, the second CD position: 2.
     */
    val position: Int? = null,

    val discs: List<Disc> = emptyList(),
) {
    override fun toString() = "$format $title"
}