package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable

@Serializable
data class CoverArtArchiveInfo(
    val artwork: Boolean = false,
    val back: Boolean = false,
    val count: Int = 0,
    val darkened: Boolean = false,
    val front: Boolean = false,
)