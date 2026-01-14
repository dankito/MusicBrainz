package net.dankito.music.musicbrainz.db.dumpreader.db

import net.codinux.util.stopwatch.Stopwatch
import java.sql.Connection
import java.sql.Statement
import kotlin.use


fun <T> Connection.newStatement(actionName: String, action: (Statement) -> T) = Stopwatch.logDuration(actionName) {
    newStatement(action)
}

fun <T> Connection.newStatement(action: (Statement) -> T) =
    this.createStatement().use(action)