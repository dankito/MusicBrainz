package net.dankito.music.musicbrainz.db.dumpreader.core.entity

data class ArtistCreditEntity(
    override val dbId: Long,
    val artistName: String,
    // we skip:
    // - artistCount: Int,
    // - refCount: Int? = null, (??)
    // - created: Instant? = null,
    // - editsPending: Int,
    // - gid: String,
) : Entity {
    override fun toString() = artistName
}