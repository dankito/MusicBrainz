package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Work(
    val id: String,
    val title: String,
    // Song, null, Mass, Audio drama, Aria, Soundtrack, Suite, Prose, Incidental music, Motet, Symphonic poem, Concerto, Sonata, Musical, Overture, Song-cycle, Poem, Quartet, Opera, Étude, Symphony, Madrigal, Ballet, Cantata, Oratorio, Partita, Play, Zarzuela, Operetta, ...
    val type: String? = null,
    @SerialName("type-id")
    val typeId: String? = null,

    val language: String? = null,
    /**
     * The language(s) used in the lyrics for this work.
     */
    @SerialName("languages")
    val lyricsLanguages: List<String> = emptyList(),

    val relations: List<Relation> = emptyList(),

    /**
     * The [International Standard Musical Work Code](https://musicbrainz.org/doc/ISWC) assigned to the work by copyright collecting agencies.
     */
    val iswcs: List<String> = emptyList(),

    val rating: Rating? = null,
    val tags: List<Tag> = emptyList(),
    val aliases: List<Alias> = emptyList(),
    val genres: List<Genre> = emptyList(),

    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val annotation: String? = null,
)