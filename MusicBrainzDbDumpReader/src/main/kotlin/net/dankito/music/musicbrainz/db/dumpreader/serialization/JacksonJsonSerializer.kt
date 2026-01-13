package net.dankito.music.musicbrainz.db.dumpreader.serialization

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import net.codinux.log.logger
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf

class JacksonJsonSerializer : Serializer {

    protected val objectMapper = ObjectMapper().apply {
        findAndRegisterModules()

        disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)

        setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL)
    }

    protected val typeFactory = objectMapper.typeFactory

    protected val log by logger()


    override fun serialize(obj: Any): ByteArray =
        objectMapper.writeValueAsBytes(obj)

    override fun <T : Any> deserialize(serializedObject: ByteArray, typeClass: KClass<T>, genericType1: KClass<*>?, genericType2: KClass<*>?): T =
        try {
            val javaType = if (typeClass.isSubclassOf(Set::class) && genericType1 != null) {
                typeFactory.constructCollectionType(Set::class.java, genericType1.java)
            } else if ((typeClass.isSubclassOf(List::class) || typeClass.isSubclassOf(Collection::class)) && genericType1 != null) {
                typeFactory.constructCollectionType(List::class.java, genericType1.java)
            } else if (typeClass.isSubclassOf(Map::class) && genericType1 != null && genericType2 != null) {
                typeFactory.constructMapType(Map::class.java, genericType1.java, genericType2.java)
            } else {
                typeFactory.constructType(typeClass.java)
            }

            objectMapper.readValue(serializedObject, javaType)
        } catch (e: Throwable) {
            log.error(e) { "Could not map JSON to $typeClass:\n${String(serializedObject)}" }
            throw e
        }

}