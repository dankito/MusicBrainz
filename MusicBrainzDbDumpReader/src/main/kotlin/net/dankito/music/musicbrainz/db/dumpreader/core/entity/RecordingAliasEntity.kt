package net.dankito.music.musicbrainz.db.dumpreader.core.entity

import java.time.Instant

data class RecordingAliasEntity(
    override val dbId: Long,
    val recordingId: Long,

    val name: String,
    val sortName: String,

    val locale: String? = null,
    val primaryForLocale: Boolean = false,
    // val editsPending: Int = 0, // not used in our case
    val lastUpdated: Instant? = null,
    val type: RecordingAliasType? = null,

    val beginDate: PartialDate? = null,
    val endDate: PartialDate? = null,
    val ended: Boolean = false,
) : Entity {
    override fun toString() = name
}