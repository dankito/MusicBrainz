package net.dankito.music.musicbrainz.restapi.serializers

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.dankito.datetime.LocalDate

object PartialLocalDateSerializer : KSerializer<LocalDate?> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("PartialLocalDate", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): LocalDate? {
        val value = decoder.decodeString()
        if (value.isBlank()) { // sometimes date strings are empty like: "date": "",
            return null
        }

        val parts = value.split("-")

        val year = parts[0].toInt()
        val month = parts.getOrNull(1)?.toInt() ?: 1
        val day = parts.getOrNull(2)?.toInt() ?: 1

        return LocalDate(year, month, day)
    }

    @OptIn(ExperimentalSerializationApi::class)
    override fun serialize(encoder: Encoder, value: LocalDate?) {
        if (value == null) {
            encoder.encodeNull()
        } else {
            encoder.encodeString(value.toString())
        }
    }

}