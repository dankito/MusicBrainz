package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class Track(
    /**
     * Optimization of the ProtoBuf model: If Track's artist name equals Release's artist name, [artistName] is set to
     * `null`. Saves approximately 400 MB disk space (= 10 %).
     *
     * On deserialization simply set it to [Release.artistName] then.
     */
    @ProtoNumber(1) val artistName: String? = null,
    @ProtoNumber(2) val title: String,

    @ProtoNumber(3) val lengthMs: Int? = null,
    /**
     * The absolute numerical position (1, 2, 3...) on that specific medium.
     */
    @ProtoNumber(4) val position: Int? = null,
    /**
     * The "label" on the cover (e.g., "A1", "01", "12").
     */
    @ProtoNumber(5) val number: String? = null,
    @ProtoNumber(6) val recordingId: String? = null,
    @ProtoNumber(7) val isDataTrack: Boolean = false,
) {
    override fun toString() = "${number.orEmpty()} $artistName - $title"
}