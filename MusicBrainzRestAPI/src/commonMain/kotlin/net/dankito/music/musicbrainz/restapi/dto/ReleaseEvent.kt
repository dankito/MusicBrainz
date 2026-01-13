package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

@Serializable
data class ReleaseEvent(
    @Serializable(with = PartialLocalDateSerializer::class)
    val date: LocalDate? = null,
    val area: Area? = null,
)