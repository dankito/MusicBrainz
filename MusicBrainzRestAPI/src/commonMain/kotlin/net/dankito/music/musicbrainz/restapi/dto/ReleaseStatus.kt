package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.ReleaseStatusSerializer

@Serializable(with = ReleaseStatusSerializer::class)
enum class ReleaseStatus(internal val apiValue: String) {

    /**
     * Any release officially sanctioned by the artist and/or their record company. Most releases will fit into this category.
     */
    Official("official"),

    /**
     * A give-away release or a release intended to promote an upcoming official release (e.g. pre-release versions, releases included with a magazine, versions supplied to radio DJs for air-play).
     */
    Promotion("promotion"),

    /**
     * An unofficial/underground release that was not sanctioned by the artist and/or the record company. This includes unofficial live recordings and pirated releases
     */
    Bootleg("bootleg"),

    /**
     * An alternate version of a release where the titles have been changed. These don't correspond to any real release and should be linked to the original release using the [transl(iter)ation relationship](https://musicbrainz.org/relationship/fc399d47-23a7-4c28-bfcf-0607a562b644).
     */
    PseudoRelease("pseudo-release"),

    /**
     * An official release that was actively withdrawn from circulation by the artist and/or their record company after being released, whether to replace it with a new version or to retire it altogether. This does not include releases that have reached the end of their “natural” life cycle, such as being sold out and out of print.
     */
    Withdrawn("withdrawn"),

    /**
     * A previously official release that was actively expunged from an artist or records company’s discography. This should not be used in cases where the release was just withdrawn, there needs to be known artist or label intent to disown the release and no longer consider it part of their discography. If it is unclear, use Withdrawn.
     */
    Expunged("expunged"),

    /**
     * A planned official release that was cancelled before being released, but for which enough info is known to still confidently list it (e.g. it was available for preorder).
     */
    Cancelled("cancelled");


    companion object {
        val byApiValue = entries.associateBy { it.apiValue }

        fun fromApiValue(apiValue: String): ReleaseStatus =
            byApiValue[apiValue.lowercase()]
                ?: throw IllegalArgumentException("Could not map API value '$apiValue' to ReleaseStatus. Valid values are ${byApiValue.keys.joinToString()}")
    }

}