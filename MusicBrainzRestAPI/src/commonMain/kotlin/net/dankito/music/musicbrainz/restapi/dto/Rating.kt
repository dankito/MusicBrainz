package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Rating(
    @SerialName("votes-count")
    val votesCount: Int,
    val value: Double? = null,
)