package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.MusicBrainzService
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

@Serializable
data class ReleaseGroup(
    val id: String,

    val title: String,
    @SerialName("primary-type-id")
    val primaryTypeId: String? = null,
    @SerialName("primary-type")
    val primaryType: ReleasePrimaryType? = null,
    @SerialName("secondary-type-ids")
    val secondaryTypeIds: List<String> = emptyList(),
    @SerialName("secondary-types")
    val secondaryTypes: List<ReleaseSecondaryType> = emptyList(),

    @SerialName("artist-credit-id")
    val artistCreditId: String? = null,
    @SerialName("artist-credit")
    val artistCredits: List<ArtistCredit> = emptyList(),

    @Serializable(with = PartialLocalDateSerializer::class)
    @SerialName("first-release-date")
    val firstReleaseDate: LocalDate? = null,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,

    /**
     * Count releases(?)
     */
    val count: Int? = null,
    val releases: List<Release> = emptyList(),

    val tags: List<Tag> = emptyList(),

    val relations: List<Relation> = emptyList(),
    @Serializable(with = EmptyStringToNullSerializer::class)
    val annotation: String? = null,
) {
    companion object {
    }


    val officialReleases: List<Release> = releases.filter { it.status == ReleaseStatus.Official }

    val primaryRelease: Release? by lazy {
        MusicBrainzService.Default.determinePrimaryRelease(officialReleases)
    }


    override fun toString() = "$primaryType $title"
}