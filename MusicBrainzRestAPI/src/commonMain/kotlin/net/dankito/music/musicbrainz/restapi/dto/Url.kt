package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable

@Serializable
data class Url(
    val id: String,
    val resource: String,
) {
    override fun toString() = resource
}