package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * As the Artist Alias type table hardly ever changes we hard code it here, so we don't need to
 * read its dump first but can apply it immediately.
 */
enum class ArtistAliasType(val dbId: Int) {
    ArtistName(1),
    LegalName(2),
    SearchHint(3);

    companion object {
        val byDbId = ArtistAliasType.entries.associateBy { it.dbId }

        fun fromDbId(dbId: Int): ArtistAliasType =
            byDbId[dbId]!!
    }
}