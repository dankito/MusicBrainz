package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class RecordingAlias(
    @ProtoNumber(1) val name: String,
    @ProtoNumber(2) val sortName: String,
    @ProtoNumber(3) val type: RecordingAliasType? = null,

    @ProtoNumber(4) val locale: String? = null,
    @ProtoNumber(5) val isPrimaryForLocale: Boolean? = null,
    @ProtoNumber(6) val lifeSpan: LifeSpan? = null,
) {
    override fun toString() = "$type $name"
}