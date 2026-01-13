package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Artist(
    val id: String,

    val name: String,
    @SerialName("sort-name")
    val sortName: String = name,

    val type: ArtistType? = null,
    @SerialName("type-id")
    val typeId: String? = null,

    /**
     * See the [page about comments](https://musicbrainz.org/doc/Disambiguation_Comment) for more information.
     */
    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,
    /**
     * See the [page about annotations](https://musicbrainz.org/doc/Annotation) for more information.
     */
    @Serializable(with = EmptyStringToNullSerializer::class)
    val annotation: String? = null,

    /**
     * One of (which is not easily deserializable):
     * - Male
     * - Female
     * - Not applicable
     * - Non-binary
     * - Other
     * Groups do not have genders.
     */
    val gender: String? = null,
    @SerialName("gender-id")
    val genderId: String? = null,
    @SerialName("life-span")
    val lifeSpan: LifeSpan? = null,

    val country: String? = null,
    /**
     * Represents the current or primary area associated with the artist.
     * - For a person, this is often the artist’s current or main location (e.g., residence, main performing country).
     * - For a band/group, this is usually the primary country or region the band is associated with.
     */
    val area: Area? = null,
    @SerialName("begin-area")
    val beginArea: Area? = null,
    @SerialName("end-area")
    val endArea: Area? = null,

    /**
     * An IPI (interested party information) code is an identifying number assigned by the CISAC database for musical rights management.
     * See [IPI](https://musicbrainz.org/doc/IPI) for more information, including how to find these codes.
     */
    val ipis: List<String> = emptyList(),
    /**
     * The International Standard Name Identifier for the artist. See [ISNI](https://musicbrainz.org/doc/ISNI) for more information.
     */
    val isnis: List<String> = emptyList(),

    /**
     * Aliases are used to store alternate names or misspellings.
     * For more information and examples, see the [page about aliases](https://musicbrainz.org/doc/Aliases).
     */
    val aliases: List<Alias> = emptyList(),
    val tags: List<Tag> = emptyList(),

    val relations: List<Relation> = emptyList(),
) {
    override fun toString() = "$name${disambiguation?.let { " ($it)" } ?: ""}"
}