package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Release(
    @ProtoNumber(1) val releaseGroupId: String,
    @ProtoNumber(2) val primaryReleaseId: String,
    @ProtoNumber(3) val title: String,
    @ProtoNumber(4) val artistName: String,
    @ProtoNumber(5) val artists: List<ArtistRef>,
    @ProtoNumber(6) val type: ReleaseType? = null,
    @ProtoNumber(7) val subTypes: List<ReleaseSubType> = emptyList(),

    @ProtoNumber(8) val releaseDate: PartialDate? = null,
    @ProtoNumber(9) val disambiguation: String? = null,
    @ProtoNumber(10) val language: String? = null,
    @ProtoNumber(11) val script: String? = null,
    @ProtoNumber(12) val barcode: String? = null,

    @ProtoNumber(13) val media: List<Medium> = emptyList(),
    @ProtoNumber(14) val variants: List<ReleaseVariant> = emptyList(),
) {
    override fun toString() = "$artistName - $title"
}