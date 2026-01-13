package net.dankito.music.musicbrainz.restapi.serializers

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.dankito.music.musicbrainz.restapi.dto.ReleaseSecondaryType

object ReleaseSecondaryTypeSerializer : KSerializer<ReleaseSecondaryType> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("ReleaseSecondaryType", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): ReleaseSecondaryType =
        ReleaseSecondaryType.fromApiValue(decoder.decodeString())

    override fun serialize(encoder: Encoder, value: ReleaseSecondaryType) {
        encoder.encodeString(value.apiValue)
    }

}