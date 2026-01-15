package net.dankito.music.musicbrainz.db.dumpreader.db

open class PeekingIterator<T>(val iterator: Iterator<T>) : Iterator<T> {

    protected var nextValue: T? = if (iterator.hasNext()) iterator.next() else null

    fun peek(): T? = nextValue

    override fun hasNext() = nextValue != null

    override fun next(): T {
        val current = nextValue ?: throw NoSuchElementException()
        nextValue = if (iterator.hasNext()) iterator.next() else null
        return current
    }
}