package net.dankito.music.musicbrainz.db.dumpreader.serialization

import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release

interface DeserializedDataConsumer {

    fun mergedArtist(artist: Artist)

    fun mergingArtistsDone() { } // optional method


    fun mergedRelease(release: Release)

    fun mergingReleasesDone() { } // optional method


    fun mergedRecording(recording: Recording)

    fun mergingRecordingsDone() { } // optional method

}