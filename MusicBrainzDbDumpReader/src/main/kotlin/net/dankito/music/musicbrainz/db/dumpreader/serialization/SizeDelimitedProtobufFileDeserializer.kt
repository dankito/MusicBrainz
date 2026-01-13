package net.dankito.music.musicbrainz.db.dumpreader.serialization

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.file.Path
import kotlin.io.path.inputStream

@OptIn(ExperimentalSerializationApi::class)
class SizeDelimitedProtobufFileDeserializer {

    inline fun <reified T : Any> deserialize(file: Path, objectDeserialized: (T) -> Unit) =
        deserialize(file.inputStream(), objectDeserialized)

    inline fun <reified T : Any> deserialize(input: InputStream, objectDeserialized: (T) -> Unit) {
        val sizeBuffer = ByteArray(4)
        val buffered = input.buffered()

        while (buffered.read(sizeBuffer) != -1) {
            val size = ByteBuffer.wrap(sizeBuffer).int
            val data = ByteArray(size)
            buffered.read(data)

            val artist = ProtoBuf.decodeFromByteArray<T>(data)
            objectDeserialized(artist)
        }
    }

}