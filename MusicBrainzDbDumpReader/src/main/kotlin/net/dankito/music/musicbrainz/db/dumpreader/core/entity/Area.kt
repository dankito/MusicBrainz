package net.dankito.music.musicbrainz.db.dumpreader.core.entity

data class Area(
    override val dbId: Long,

    /*
    While iso_3166_1 handles countries, there are also iso_3166_2 (for states/provinces) and iso_3166_3 (for historical country codes).
     */
) : Entity {
}