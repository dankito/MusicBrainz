package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Area(
    @ProtoNumber(1) val name: String,
    @ProtoNumber(2) val type: AreaType? = null,

    // TODO: in REST API iso3166_1Codes is a list
    @ProtoNumber(3) val isoCode: String? = null,
    @ProtoNumber(4) val comment: String? = null,
    @ProtoNumber(5) val lifeSpan: LifeSpan? = null,
) {
    override fun toString() = name
}