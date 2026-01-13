package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class ArtistRef(
    @ProtoNumber(1) val id: String,
    @ProtoNumber(2) val name: String,
    @ProtoNumber(3) val type: ArtistType? = null,
    @ProtoNumber(4) val disambiguation: String? = null,
) {
    override fun toString() = "$type $name"
}