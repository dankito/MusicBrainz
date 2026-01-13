package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.music.musicbrainz.restapi.serializers.EmptyStringToNullSerializer

@Serializable
data class Event(
    val id: String,
    val name: String,

    @Serializable(with = EmptyStringToNullSerializer::class)
    val time: String? = null,
    @SerialName("life-span")
    val lifeSpan: LifeSpan? = null,
    val cancelled: Boolean = false,

    val type: String? = null,
    @SerialName("type-id")
    val typeId: String? = null,

    @Serializable(with = EmptyStringToNullSerializer::class)
    val setlist: String? = null,

    @Serializable(with = EmptyStringToNullSerializer::class)
    val disambiguation: String? = null,
) {
    override fun toString() = "$type $name"
}