package net.dankito.music.musicbrainz.db.dumpreader.serialization

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.serializer
import net.codinux.log.logger
import kotlin.reflect.KClass

@OptIn(ExperimentalSerializationApi::class, InternalSerializationApi::class)
class KotlinxSerializationProtobufSerializer : Serializer {

    private val protobuf = ProtoBuf {

    }

    private val log by logger()


    override fun serialize(obj: Any): ByteArray {
        val serializer = obj::class.serializer()

        return encode(serializer, obj)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : Any> encode(serializer: SerializationStrategy<T>, obj: Any): ByteArray {
        // By using this private helper, we cast the object to the type the serializer expects
        return protobuf.encodeToByteArray(serializer, obj as T)
    }

    override fun <T : Any> deserialize(serializedObject: ByteArray, typeClass: KClass<T>, genericType1: KClass<*>?, genericType2: KClass<*>?): T =
        try {
            val decoded: T = protobuf.decodeFromByteArray(typeClass.serializer(), serializedObject)
            decoded
        } catch (e: Throwable) {
            log.error(e) { "Could not map Protobuf to $typeClass:\n${serializedObject.toHexString()}" }
            throw e
        }

}