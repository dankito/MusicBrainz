package net.dankito.music.musicbrainz.db.dumpreader.model

enum class ArtistType {
    Person,
    Group,
    Orchestra,
    Choir,

    /**
     * This indicates an individual fictional character.
     */
    Character,
    Other,
}