package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * As the ReleaseGroup Alias type table hardly ever changes we hard code it here, so we don't need to
 * read its dump first but can apply it immediately.
 */
enum class ReleaseGroupAliasType(val dbId: Int) {
    ReleaseGroupName(1),
    SearchHint(2);

    companion object {
        val byDbId = entries.associateBy { it.dbId }

        fun fromDbId(dbId: Int): ReleaseGroupAliasType =
            byDbId[dbId]!!
    }
}