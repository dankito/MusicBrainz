package net.dankito.music.musicbrainz.restapi.extensions

import net.dankito.music.musicbrainz.restapi.dto.ArtistCredit

val List<ArtistCredit>.artistName: String
    get() = this.joinToString("") { it.name + (it.joinPhrase ?: "") }