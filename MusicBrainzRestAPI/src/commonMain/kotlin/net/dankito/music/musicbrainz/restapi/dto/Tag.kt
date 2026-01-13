package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable

@Serializable
data class Tag(
    val name: String,
    val count: Int,
) {
    override fun toString() = "$name ($count)"
}