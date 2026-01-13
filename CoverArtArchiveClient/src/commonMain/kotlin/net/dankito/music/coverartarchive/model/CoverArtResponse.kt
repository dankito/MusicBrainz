package net.dankito.music.coverartarchive.model

import kotlinx.serialization.Serializable

@Serializable
data class CoverArtResponse(
    val images: List<CoverArtImage>,
    /**
     * URL to the MusicBrainz release or to the release from which the art of the release grop was sourced.
     */
    val release: String
) {
    override fun toString() = images.joinToString("\n")
}