package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * As the Release Alias type table hardly ever changes we hard code it here, so we don't need to
 * read its dump first but can apply it immediately.
 */
enum class ReleaseAliasType(val dbId: Int) {
    ReleaseName(1),
    SearchHint(2);

    companion object {
        val byDbId = ReleaseAliasType.entries.associateBy { it.dbId }

        fun fromDbId(dbId: Int): ReleaseAliasType =
            byDbId[dbId]!!
    }
}