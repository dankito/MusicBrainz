package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

@Serializable
data class Release(
    val id: String,
    val title: String,

    @SerialName("status-id")
    val statusId: String? = null,
    val status: ReleaseStatus? = null,

    @SerialName("artist-credit-id")
    val artistCreditId: String? = null,
    @SerialName("artist-credit")
    val artistCredits: List<ArtistCredit> = emptyList(),

    /**
     * XW = Worldwide
     * XE = Europe (for European releases where specific country unknown)
     * see: [https://musicbrainz.org/doc/Release/Country](https://musicbrainz.org/doc/Release/Country)
     */
    val country: String? = null,
    val quality: String? = null,

    /**
     * When this specific release came out.
     * - Belongs to the Release
     * - Can differ between releases in the same Release Group
     * - Often country- or edition-specific
     */
    @Serializable(with = PartialLocalDateSerializer::class)
    val date: LocalDate? = null,
    /**
     * When the Release Group was released for the first time anywhere.
     * - Derived at the Release Group level
     * - Equals the earliest valid date of any release in the group
     * - Independent of country, format, or reissues
     * - Often auto-computed by MusicBrainz
     * This answers the question: “When was this album originally released?”
     */
    @Serializable(with = PartialLocalDateSerializer::class)
    @SerialName("first-release-date")
    val firstReleaseDate: LocalDate? = null,

    @SerialName("track-count")
    val trackCount: Int? = null,
    /**
     * Count releases(?)
     */
    val count: Int? = null,
    @SerialName("release-group")
    val releaseGroup: ReleaseGroup? = null,
    @SerialName("release-events")
    val releaseEvents: List<ReleaseEvent>? = null,

    val asin: String? = null,
    val barcode: String? = null,
    @SerialName("cover-art-archive")
    val coverArtArchive: CoverArtArchiveInfo? = null,

    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,

    @SerialName("text-representation")
    val textRepresentation: TextRepresentation? = null,

    val media: List<Medium> = emptyList(),

    @SerialName("packaging-id")
    val packagingId: String? = null,
    val packaging: String? = null,

    val tags: List<Tag> = emptyList(),

    val relations: List<Relation> = emptyList(),
    @Serializable(with = EmptyStringToNullSerializer::class)
    val annotation: String? = null,
) {
    override fun toString() = "$status $title"
}