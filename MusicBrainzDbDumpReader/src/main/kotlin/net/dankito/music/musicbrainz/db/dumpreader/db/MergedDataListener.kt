package net.dankito.music.musicbrainz.db.dumpreader.db

import net.dankito.music.musicbrainz.db.dumpreader.model.Area
import java.sql.Connection

interface MergedDataListener {

    fun mergedArtistData(connection: Connection, areas: Map<Long, Area>)

    fun mergedReleaseData(connection: Connection)

    fun mergedRecordingData(connection: Connection)

}