package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LabelInfo(
    @SerialName("catalog-number")
    val catalogNumber: String? = null,
    val label: Label? = null,
)