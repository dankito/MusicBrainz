package net.dankito.music.musicbrainz.db.dumpreader.test

import net.dankito.music.musicbrainz.db.dumpreader.serialization.DeserializedDataConsumer
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import java.io.Closeable
import java.util.concurrent.atomic.AtomicLong

open class CountingDeserializedDataConsumerWrapper(
    protected val wrappedConsumer: DeserializedDataConsumer
) : DeserializedDataConsumer, Closeable {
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

        wrappedConsumer.mergedArtist(artist)
    }

    override fun mergedRelease(release: Release) {
        _countReleases.incrementAndGet()

        wrappedConsumer.mergedRelease(release)
    }

    override fun mergedRecording(recording: Recording) {
        _countRecordings.incrementAndGet()

        wrappedConsumer.mergedRecording(recording)
    }


    override fun close() {
        (wrappedConsumer as? Closeable)?.close()
    }
}