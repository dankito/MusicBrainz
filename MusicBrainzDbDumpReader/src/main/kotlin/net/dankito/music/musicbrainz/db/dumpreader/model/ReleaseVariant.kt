package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class ReleaseVariant(
    @ProtoNumber(1) val id: String,
    // TODO: may add title and artistName

    @ProtoNumber(2) val releaseDate: PartialDate? = null,
    @ProtoNumber(3) val countryCode: String? = null,
    @ProtoNumber(4) val packaging: ReleasePackaging? = null,
) {
    override fun toString() = "$countryCode $releaseDate $packaging $id"
}