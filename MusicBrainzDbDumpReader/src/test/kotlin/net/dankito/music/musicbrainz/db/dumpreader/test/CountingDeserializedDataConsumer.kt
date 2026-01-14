package net.dankito.music.musicbrainz.db.dumpreader.test

import net.dankito.music.musicbrainz.db.dumpreader.serialization.DeserializedDataConsumer
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import java.util.concurrent.atomic.AtomicLong

open class CountingDeserializedDataConsumer : DeserializedDataConsumer {
    private val _countArtists = AtomicLong(0)
    private val _countReleases = AtomicLong(0)
    private val _countRecordings = AtomicLong(0)

    val countArtists: Long
        get() = _countArtists.get()

    val countReleases: Long
        get() = _countReleases.get()

    val countRecordings: Long
        get() = _countRecordings.get()


    override fun mergedArtist(artist: Artist) {
        _countArtists.incrementAndGet()
    }

    override fun mergedRelease(release: Release) {
        _countReleases.incrementAndGet()
    }

    override fun mergedRecording(recording: Recording) {
        _countRecordings.incrementAndGet()
    }
}