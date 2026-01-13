package net.dankito.music.musicbrainz.restapi.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.dankito.datetime.LocalDate
import net.dankito.music.musicbrainz.restapi.serializers.PartialLocalDateSerializer

@Serializable
data class Alias(
    val name: String,
    @SerialName("sort-name")
    val sortName: String,

    val ended: Boolean? = null,
    @Serializable(with = PartialLocalDateSerializer::class)
    val begin: LocalDate? = null,
    @Serializable(with = PartialLocalDateSerializer::class)
    val end: LocalDate? = null,
    val locale: String? = null,
    val primary: Boolean? = null,
    val type: String? = null,
    @SerialName("type-id")
    val typeId: String? = null,
) {
    override fun toString() = "$name${locale?.let { " ($it)" }.orEmpty()}${type?.let { " ($it)" }.orEmpty()}"
}