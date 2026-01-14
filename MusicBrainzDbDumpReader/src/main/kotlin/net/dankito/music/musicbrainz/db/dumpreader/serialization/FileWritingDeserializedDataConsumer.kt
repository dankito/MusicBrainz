package net.dankito.music.musicbrainz.db.dumpreader.serialization

import java.io.Closeable
import java.nio.file.Path
import kotlin.io.path.outputStream

abstract class FileWritingDeserializedDataConsumer(outputDir: Path, fileExtension: String) : DeserializedDataConsumer, Closeable {

    private val artistFileLazy = lazy { outputDir.resolve("artists.$fileExtension").outputStream().buffered() }
    protected val artistFile by artistFileLazy

    private val releaseFileLazy = lazy { outputDir.resolve("releases.$fileExtension").outputStream().buffered() }
    protected val releaseFile by releaseFileLazy

    private val recordingFileLazy = lazy { outputDir.resolve("recordings.$fileExtension").outputStream().buffered() }
    protected val recordingFile by recordingFileLazy


    override fun mergingArtistsDone() {
        if (artistFileLazy.isInitialized()) { // only close if artistFile has already been called / initialized ...
            artistFile.close() // ... otherwise artistFile.close() would create an empty file, may overwriting unnecessarily previous data
        }
    }

    override fun mergingReleasesDone() {
        if (releaseFileLazy.isInitialized()) {
            releaseFile.close()
        }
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