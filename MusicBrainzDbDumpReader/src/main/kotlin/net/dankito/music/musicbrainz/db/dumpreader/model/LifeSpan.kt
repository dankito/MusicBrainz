package net.dankito.music.musicbrainz.db.dumpreader.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

/**
 * The begin and end dates indicate when an artist started and finished its existence. Its exact meaning depends on the type of artist:
 *
 * - For a person
 *   Begin date represents date of birth, and end date represents date of death.
 *
 * - For a group (or orchestra/choir)
 *   Begin date represents the date the group first formed, and the end date represents the date when the group last dissolved.
 *
 * - For a character
 *   Begin date represents the date (in real life) when the character concept was created. The end date should not be set. These fields do not hold fictional birth and death dates.
 *
 * - For others
 *   These fields are currently undefined for artists of the type Other.
 */
@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class LifeSpan(
    /**
     * There are really cases where [ended] is `true` but [end] is `null`.
     */
    @ProtoNumber(1) val ended: Boolean? = null,

    /**
     * There are really cases where [begin] is `null` but [end] is not `null`.
     */
    @ProtoNumber(2) val begin: PartialDate? = null,

    @ProtoNumber(3) val end: PartialDate? = null,
) {
    override fun toString() = "$begin - $end"
}