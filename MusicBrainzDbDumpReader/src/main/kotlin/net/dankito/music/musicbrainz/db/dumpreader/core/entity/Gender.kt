package net.dankito.music.musicbrainz.db.dumpreader.core.entity

/**
 * As the Gender table hardly ever changes we hard code it here, so we don't need to
 * read its dump first but can apply it immediately.
 */
enum class Gender(val dbId: Int) {
    Male(1),
    Female(2),
    NotApplicable(4),
    NonBinary(5),
    Other(3);

    companion object {
        val byDbId = Gender.entries.associateBy { it.dbId }

        fun fromDbId(dbId: Int): Gender =
            byDbId[dbId]!!
    }
}