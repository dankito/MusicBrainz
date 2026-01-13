package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

@Serializable
data class Relation(
    // performance, recorded at, producer, instrument, remixer, vocal, performer, conductor, performing orchestra, DJ-mix, mix-DJ, engineer, editor, mix, programming, phonographic copyright, recorded in, recording, remix, part of, IMDB samples, arranger, free streaming, other databases, mashes up, download for free, samples material, compilation, mixed at, produced in, streaming, karaoke, edit, vocal arranger, license, samples from artist, remaster, purchase for download, misc, music video, chorus master, orchestrator, mastering, instrumental, produced for, video director, instrument arranger, publishing, first track release, secondhandsongs, creative direction, balance, video shot at, video shot in, video appearance, photography, sound, artists and repertoire, choreographer, design/illustration, allmusic, engineered in, art direction, produced at, engineered at, audio, mixed in, booking, legal representation, arranged at, edited at, crowdfunding, arranged in, edited in, remixed in, compiler, remixed at, mixed for, animation, audio director, concertmaster, arranged for, video copyright, illustration, instrument technician, cinematographer, graphic design, design, a cappella, recorded during, field recordist, broadcast, artwork, sound effects, edited for, commentary, remixed for, dedication, ...
    val type: String,
    @SerialName("target-id")
    val targetId: String? = null,
    // work, event, artist, recording, place, label, area, series, url, release, release_group, genre, instrument
    @SerialName("target-type")
    val targetType: String? = null,
    val direction: String,

    val ended: Boolean = false,
    @Serializable(with = PartialLocalDateSerializer::class)
    val begin: LocalDate? = null,
    @Serializable(with = PartialLocalDateSerializer::class)
    val end: LocalDate? = null,

    // targets:
    val artist: Artist? = null,
    val recording: Recording? = null,
    val release: Release? = null,
    val work: Work? = null,
    val url: Url? = null,
    val event: Event? = null,

    // there are also:
    // - attribute-ids: { }, e.g. { number: "<uuid>" }
    // - attributes: [], e.g. [ "number" }
    // - attribute-values: {}, e.g. { number: "op. 68" }
    // - ordering-key: Int?
    val attributes: List<String> = emptyList(),
) {
    override fun toString() = "$type ${artist ?: recording ?: release ?: work ?: url ?: event}"
}