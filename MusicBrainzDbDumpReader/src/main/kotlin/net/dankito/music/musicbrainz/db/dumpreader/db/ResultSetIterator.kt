package net.dankito.music.musicbrainz.db.dumpreader.db

open class ResultSetIterator<T>(
    protected val resultSet: java.sql.ResultSet,
    protected val mapper: (java.sql.ResultSet) -> T
) : Iterator<T> {
    protected var hasNextValue = resultSet.next()

    override fun hasNext(): Boolean = hasNextValue

    override fun next(): T {
        val value = mapper(resultSet)
        hasNextValue = resultSet.next()
        return value
    }

    open fun toList(): List<T> =
        asSequence().toList()

}