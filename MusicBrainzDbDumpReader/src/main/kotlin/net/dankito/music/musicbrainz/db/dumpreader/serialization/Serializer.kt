package net.dankito.music.musicbrainz.db.dumpreader.serialization

import kotlin.reflect.KClass

interface Serializer {

    companion object {
        val Default = JacksonJsonSerializer()
    }


    fun serialize(obj: Any): ByteArray

    fun <T : Any> deserialize(serializedObject: ByteArray, typeClass: KClass<T>, genericType1: KClass<*>? = null, genericType2: KClass<*>? = null): T

}