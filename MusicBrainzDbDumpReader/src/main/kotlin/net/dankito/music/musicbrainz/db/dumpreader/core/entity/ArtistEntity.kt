package net.dankito.music.musicbrainz.db.dumpreader.core.entity

import java.time.Instant

data class ArtistEntity(
    override val dbId: Long,
    val id: String,
    val name: String,
    val sortName: String,
    val beginDate: PartialDate? = null,
    val endDate: PartialDate? = null,
    val type: ArtistType? = null,
    /**
     * The current/primary country associated with the artist.
     * This is the field where the artist's country value is derived from.
     */
    val area: Long? = null,
    val gender: Gender? = null,
    val comment: String? = null,
    // val editsPending: Int = 0, // not used in our case
    val lastUpdated: Instant? = null,
    val ended: Boolean = false,
    /**
     * Where the artist started (e.g., a specific city like "Abingdon-on-Thames").
     */
    val beginArea: Long? = null,
    /**
     * Where the artist ended (for dissolved bands or deceased persons).
     */
    val endArea: Long? = null,
) : Entity {
    override fun toString() = name
}