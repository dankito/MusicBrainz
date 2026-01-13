package net.dankito.music.musicbrainz.db.dumpreader.core.entity

import java.time.Instant

data class RecordingEntity(
    override val dbId: Long,
    val id: String,
    val name: String,
    val artistCreditId: Long,

    val length: Int? = null,
    val comment: String? = null,
    // val editsPending: Int = 0, // not used in our case
    val lastUpdated: Instant? = null,
    val isVideo: Boolean = false,
) : Entity {
    override fun toString() = name
}