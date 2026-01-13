package net.dankito.music.musicbrainz.restapi.dto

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