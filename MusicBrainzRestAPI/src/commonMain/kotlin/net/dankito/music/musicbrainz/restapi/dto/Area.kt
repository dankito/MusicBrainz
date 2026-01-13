package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Area(
    val id: String,
    val name: String,
    @SerialName("sort-name")
    val sortName: String,
    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,

    val type: AreaType? = null,
    @SerialName("type-id")
    val typeId: String? = null,

    @SerialName("iso-3166-1-codes")
    val iso3166_1Codes: List<String> = emptyList(),
) {
    override fun toString() = name
}