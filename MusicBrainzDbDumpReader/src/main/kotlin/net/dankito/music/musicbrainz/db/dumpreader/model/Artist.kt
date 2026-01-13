package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Artist(
    @ProtoNumber(1) val id: String,
    @ProtoNumber(2) val name: String,
    @ProtoNumber(3) val sortName: String,
    @ProtoNumber(4) val type: ArtistType? = null,

    @ProtoNumber(5) val disambiguation: String? = null,
    @ProtoNumber(6) val gender: Gender? = null,

    @ProtoNumber(7) val lifeSpan: LifeSpan? = null,
    /**
     * Represents the current or primary area associated with the artist.
     * - For a person, this is often the artist’s current or main location (e.g., residence, main performing country).
     * - For a band/group, this is usually the primary country or region the band is associated with.
     */
    @ProtoNumber(8) val country: Area? = null,
    @ProtoNumber(9) val beginArea: Area? = null,
    @ProtoNumber(10) val endArea: Area? = null,

    @ProtoNumber(11) val aliases: List<ArtistAlias> = emptyList(),

    // TODO:
//    val relations: List<Relation> = emptyList(),

    /**
     * An IPI (interested party information) code is an identifying number assigned by the CISAC database for musical rights management.
     * See [IPI](https://musicbrainz.org/doc/IPI) for more information, including how to find these codes.
     */
//    val ipis: List<String> = emptyList(),
    /**
     * The International Standard Name Identifier for the artist. See [ISNI](https://musicbrainz.org/doc/ISNI) for more information.
     */
//    val isnis: List<String> = emptyList(),

    /**
     * See the [page about annotations](https://musicbrainz.org/doc/Annotation) for more information.
     */
    // but is in mbdump-derived.tar.bzip2 - which also has a more restrictive license -, not in mbdump.tar.bzip2
//    val annotation: String? = null,
) {
    override fun toString() = "$type $name"
}