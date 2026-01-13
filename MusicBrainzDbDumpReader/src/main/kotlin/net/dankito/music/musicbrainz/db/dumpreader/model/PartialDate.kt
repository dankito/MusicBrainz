package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class PartialDate(
    @ProtoNumber(1) val year: Int,
    @ProtoNumber(2) val month: Int? = null,
    @ProtoNumber(3) val day: Int? = null,
) {
    fun toIsoString(): String =
        "${year.toString().padStart(4, '0')}-${(month ?: 1).toString().padStart(2, '0')}-${(day ?: 1).toString().padStart(2, '0')}"

    override fun toString() = "$year${month?.let { "-$month" } ?: ""}${day?.let { "-$day" } ?: ""}"
}