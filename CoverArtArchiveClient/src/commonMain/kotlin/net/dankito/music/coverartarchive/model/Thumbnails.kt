package net.dankito.music.coverartarchive.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * File naming
 *
 * Files are named using integers derived from the current high resolution system time, for example via the
 * `Time::HiRes::time` function in Perl. The exact formula to create a new file name is:
 * ```
 *    int((time() - 1327528905) * 100)
 * ```
 * This filename is allocated by MusicBrainz at the time of upload, and will never change.
 */
@Serializable
data class Thumbnails(
    @SerialName("250") val w250: String? = null,
    @SerialName("500") val w500: String? = null,
    @SerialName("1200") val w1200: String? = null,
    /**
     * "small" and "large" are deprecated keys and are equivalent to "250" and "500", respectively
     */
    val small: String? = null,
    /**
     * "small" and "large" are deprecated keys and are equivalent to "250" and "500", respectively
     */
    val large: String? = null
) {
    override fun toString() = "small = ${small ?: w250}, large = ${large ?: w500}"
}