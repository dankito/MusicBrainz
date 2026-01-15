package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Medium(
    /**
     * This is the ordinal number of the medium within a release.
     * For example, if a release is a 2-CD set, the first CD has position: 1, the second CD position: 2.
     *
     * For the ProtoBuf model: Is set to `null` if it's the only medium. On deserialization simply set it to `1` then.
     */
    @ProtoNumber(1) val position: Int? = null,

    @ProtoNumber(2) val formatId: Int? = null,
    /**
     * Usually contains descriptions like "Disc 1" or specific subtitles for multi-disc sets.
     * It's often empty for single-disc releases.
     */
    @ProtoNumber(3) val name: String? = null,

    @ProtoNumber(4) val tracks: List<Track> = emptyList(),
) {
    override fun toString() = "${position ?: 1} ${formatId ?: "Unknown format"} ${tracks.size} tracks"
}