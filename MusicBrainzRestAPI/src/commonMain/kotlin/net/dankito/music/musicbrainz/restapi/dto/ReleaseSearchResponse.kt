package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

@Serializable
data class ReleaseSearchResponse(
    val score: Int,
    val id: String,

    val title: String,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,

    val quality: String? = null,
    @SerialName("status-id")
    val statusId: String? = null,
    val status: ReleaseStatus? = null,

    @SerialName("artist-credit-id")
    val artistCreditId: String? = null,
    @SerialName("artist-credit")
    val artistCredits: List<ArtistCredit> = emptyList(),

    val country: String? = null,
    @Serializable(with = PartialLocalDateSerializer::class)
    val date: LocalDate? = null,

    @SerialName("track-count")
    val trackCount: Int,
    /**
     * Count releases(?)
     */
    val count: Int,
    @SerialName("release-group")
    val releaseGroup: ReleaseGroup,
    @SerialName("release-events")
    val releaseEvents: List<ReleaseEvent>? = null,

    val media: List<Medium> = emptyList(),

    @SerialName("text-representation")
    val textRepresentation: TextRepresentation? = null,

    val tags: List<Tag> = emptyList(),

    val barcode: String? = null,
    val asin: String? = null,

    @SerialName("packaging-id")
    val packagingId: String? = null,
    val packaging: String? = null,

    @SerialName("label-info")
    val labelInfo: List<LabelInfo> = emptyList(),
) {
    override fun toString() = "$status $title${disambiguation?.let { " ($it)" }.orEmpty()}"
}