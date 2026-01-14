package net.dankito.music.musicbrainz.db.dumpreader.test

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.ObjectMapper
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import java.io.Closeable
import java.nio.file.Path
import kotlin.io.path.outputStream

class NdJsonCreatorDeserializedDataConsumer(outputDir: Path) : CountingDeserializedDataConsumer(), Closeable {

    private val artistFileLazy = lazy { outputDir.resolve("artists.ndjson").outputStream().bufferedWriter() }
    private val artistFile by artistFileLazy

    private val releaseFileLazy = lazy { outputDir.resolve("releases.ndjson").outputStream().bufferedWriter() }
    private val releaseFile by releaseFileLazy

    private val recordingFileLazy = lazy { outputDir.resolve("recordings.ndjson").outputStream().bufferedWriter() }
    private val recordingFile by recordingFileLazy

    private val mapper = ObjectMapper().apply {
        findAndRegisterModules()
        setDefaultPropertyInclusion(JsonInclude.Include.NON_EMPTY)
    }


    override fun mergedArtist(artist: Artist) {
        super.mergedArtist(artist)
        artistFile.appendLine(mapper.writeValueAsString(artist))
    }

    override fun mergingArtistsDone() {
        if (artistFileLazy.isInitialized()) { // only close if artistFile has already been called / initialized ...
            artistFile.close() // ... otherwise artistFile.close() would create an empty file, may overwriting unnecessarily previous data
        }
    }


    override fun mergedRelease(release: Release) {
        super.mergedRelease(release)
        releaseFile.appendLine(mapper.writeValueAsString(release))
    }

    override fun mergingReleasesDone() {
        if (releaseFileLazy.isInitialized()) {
            releaseFile.close()
        }
    }


    override fun mergedRecording(recording: Recording) {
        super.mergedRecording(recording)
        recordingFile.appendLine(mapper.writeValueAsString(recording))
    }

    override fun mergingRecordingsDone() {
        if (recordingFileLazy.isInitialized()) {
            recordingFile.close()
        }
    }


    override fun close() {
        mergingArtistsDone()
        mergingReleasesDone()
        mergingRecordingsDone()
    }
}