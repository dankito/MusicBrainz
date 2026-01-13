package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * As the Artist type table hardly ever changes we hard code it here, so we don't need to
 * read its dump first but can apply it immediately.
 */
enum class ArtistType(val dbId: Int) {
    Person(1),
    Group(2),
    Choir(6),
    Orchestra(5),
    Character(4),
    Other(3);

    companion object {
        val byDbId = ArtistType.entries.associateBy { it.dbId }

        fun fromDbId(dbId: Int): ArtistType =
            byDbId[dbId]!!
    }
}