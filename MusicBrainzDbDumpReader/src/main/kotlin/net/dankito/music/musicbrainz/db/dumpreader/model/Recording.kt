package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Recording(
    @ProtoNumber(1) val id: String,
    @ProtoNumber(2) val title: String,
    @ProtoNumber(3) val artistName: String,
    @ProtoNumber(4) var artists: List<ArtistRef>,
    @ProtoNumber(5) val disambiguation: String? = null,

    @ProtoNumber(6) val length: Int? = null,
    @ProtoNumber(7) val releaseDate: PartialDate? = null,
    @ProtoNumber(8) val isVideo: Boolean? = null,

    /**
     * The [International Standard Recording Code](https://musicbrainz.org/doc/ISRC) assigned to the recording.
     */
    @ProtoNumber(9) val isrcs: List<String> = emptyList(),

    @ProtoNumber(10) val aliases: List<RecordingAlias> = emptyList(),

    // TODO:
//    val relations: List<Relation> = emptyList(),

    // but is in mbdump-derived.tar.bzip2 - which also has a more restrictive license -, not in mbdump.tar.bzip2
//    val annotation: String? = null,
) {
    override fun toString() = "$artistName - $title"
}