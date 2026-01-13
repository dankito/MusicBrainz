package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Genre(
    val id: String,
    val name: String,
    val count: String,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,
)