package net.dankito.music.coverartarchive.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CoverArtImage(

    /**
     * archive.org's internal file id.
     */
    val id: String,

    /**
     * The full coverartarchive.org url to the original image.
     */
    val image: String,

    /**
     * Object containing the keys "250", "500", and "1200" linking to thumbnails of those sizes (in pixels);
     * "small" and "large" are deprecated keys and are equivalent to "250" and "500", respectively.
     */
    val thumbnails: Thumbnails,

    /**
     * List of zero or more types for the image ([see the list](https://musicbrainz.org/doc/Cover_Art/Types).
     */
    val types: List<String> = emptyList(),

    /**
     * Indicates if this is the "main front" (returned by /front).
     */
    val front: Boolean = false,

    /**
     * Indicates if this is the "main back" (returned by /back).
     */
    val back: Boolean = false,

    /**
     * A free text comment.
     */
    val comment: String? = null, // often an empty string

    /**
     * Whether the image was approved by the musicbrainz edit system.
     */
    val approved: Boolean = false,

    /**
     * The edit id on musicbrainz (e.g. 123).
     */
    @SerialName("edit") val editId: Int = -1,
) {
    val fullImageUrl: String? by lazy { image ?: thumbnails.w1200 }

    val smallImageUrl: String? by lazy { thumbnails.small ?: thumbnails.w250 ?: thumbnails.w500 ?: thumbnails.large }

    override fun toString() = "${types.firstOrNull() ?: (if (front) "Front" else if (back) "Back" else "Unknown")} $image $thumbnails"
}