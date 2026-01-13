package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Disc(
    val id: String,
    val sectors: Int? = null,
    @SerialName("offset-count")
    val offsetCount: Int? = null,
    val offsets: List<Int> = emptyList(),
)