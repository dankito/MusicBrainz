package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable

@Serializable
data class TextRepresentation(
    val script: String? = null,
    val language: String? = null,
)