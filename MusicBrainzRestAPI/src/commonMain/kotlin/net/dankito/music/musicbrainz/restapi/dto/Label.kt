package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Label(
    val id: String,
    val name: String,
    @SerialName("sort-name")
    val sortName: String? = null,
    // Production, ...
    val type: String? = null,
    @SerialName("type-id")
    val typeId: String? = null,

    @SerialName("label-code")
    val labelCode: String? = null,

    val genres: List<Genre> = emptyList(),
    val aliases: List<Alias> = emptyList(),
    val tags: List<Tag> = emptyList(),

    val disambiguation: String? = null, // is often an empty string -> map to null
) {
    override fun toString() = name
}