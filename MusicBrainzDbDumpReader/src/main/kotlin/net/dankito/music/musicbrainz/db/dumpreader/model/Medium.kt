package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Medium(
    @ProtoNumber(1) val title: String? = null,
    /**
     * This is the ordinal number of the medium within a release.
     * For example, if a release is a 2-CD set, the first CD has position: 1, the second CD position: 2.
     */
    @ProtoNumber(2) val position: Int? = null,
)