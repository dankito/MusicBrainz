package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

/**
 * The begin and end dates indicate when an artist started and finished its existence. Its exact meaning depends on the type of artist:
 *
 *     For a person
 *         Begin date represents date of birth, and end date represents date of death.
 *
 *     For a group (or orchestra/choir)
 *         Begin date represents the date the group first formed, and the end date represents the date when the group last dissolved.
 *
 *     For a character
 *         Begin date represents the date (in real life) when the character concept was created. The end date should not be set. These fields do not hold fictional birth and death dates.
 *
 *     For others
 *         These fields are currently undefined for artists of the type Other.
 */
@Serializable
data class LifeSpan(
    val ended: Boolean? = null,
    @Serializable(with = PartialLocalDateSerializer::class)
    val begin: LocalDate? = null,
    @Serializable(with = PartialLocalDateSerializer::class)
    val end: LocalDate? = null,
) {
    override fun toString() = "$begin - $end"
}