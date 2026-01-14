package net.dankito.music.musicbrainz.db.dumpreader.serialization

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import net.dankito.music.musicbrainz.db.dumpreader.model.Artist
import net.dankito.music.musicbrainz.db.dumpreader.model.Recording
import net.dankito.music.musicbrainz.db.dumpreader.model.Release
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.file.Path

@OptIn(ExperimentalSerializationApi::class)
class SizeDelimitedProtobufDeserializedDataConsumer(outputDir: Path) : FileWritingDeserializedDataConsumer(outputDir, "bin"), DeserializedDataConsumer {

    private val protoBuf = ProtoBuf {

    }


    override fun mergedArtist(artist: Artist) {
        val bytes = protoBuf.encodeToByteArray(artist)
        writeEntity(artistFile, bytes)
    }

    override fun mergedRelease(release: Release) {
        val bytes = protoBuf.encodeToByteArray(release)
        writeEntity(releaseFile, bytes)
    }

    override fun mergedRecording(recording: Recording) {
        val bytes = protoBuf.encodeToByteArray(recording)
        writeEntity(recordingFile, bytes)
    }


    private fun writeEntity(output: OutputStream, dataBytes: ByteArray) {
        val sizeBuffer = ByteBuffer.allocate(4).putInt(dataBytes.size)
        output.write(sizeBuffer.array())

        output.write(dataBytes)
    }

}