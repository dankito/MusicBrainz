package net.dankito.music.musicbrainz.restapi

import net.codinux.kotlin.concurrent.collections.ConcurrentList
import net.codinux.log.collection.ConcurrentMap
import net.codinux.log.collection.getOrPut

open class SimpleCache<Key, Value>(
    protected val maxSize: Int? = null
) {

    protected open val cache = ConcurrentMap<Key, Value>()

    protected open val orderByRecency = ConcurrentList<Key>()

    open fun getOrPut(key: Key, createObject: (Key) -> Value): Value {
        if (maxSize != null && orderByRecency.contains(key)) {
            orderByRecency.remove(key)
            orderByRecency.add(0, key)
        }

        return cache.getOrPut(key) {
            val value = createObject(key)
            orderByRecency.add(0, key)
            value
        }
    }

    open suspend fun getOrPutAsync(key: Key, createObject: suspend (Key) -> Value): Value {
        if (maxSize != null && orderByRecency.contains(key)) {
            orderByRecency.remove(key)
            orderByRecency.add(0, key)
        }

        return cache.getOrPutAsync(key) {
            val value = createObject(key)
            orderByRecency.add(0, key)
            value
        }
    }

    /**
     * Returns the value for the given [key] if the value is present and not `null`.
     * Otherwise, calls the [defaultValue] function,
     * puts its result into the map under the given key and returns the call result.
     *
     * Note that the operation is not guaranteed to be atomic if the map is being modified concurrently.
     */
    suspend fun <K, V> ConcurrentMap<K, V>.getOrPutAsync(key: K, defaultValue: suspend () -> V): V {
        get(key)?.let { value ->
            return value
        }

        val newValue = defaultValue()

        put(key, newValue)

        return newValue
    }
}