package net.dankito.music.musicbrainz.db.dumpreader

import assertk.assertThat
import assertk.assertions.isGreaterThan
import net.dankito.music.musicbrainz.db.dumpreader.test.TestData
import java.nio.file.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.inputStream
import kotlin.test.Test

class MusicBrainzDbDumpReaderTest {

    companion object {
        private val CoreDbDumpTarArchive = TestData.CoreDbDumpTarArchive

        private val OutputDirectory = TestData.OutputDirectory
    }


    private val underTest = MusicBrainzDbDumpReader()


    @Test
    fun readCoreDbDump() {
        underTest.readCoreDbDump(CoreDbDumpTarArchive.inputStream(), OutputDirectory)

        val countArtists = getCountFiles(OutputDirectory.resolve("artistEntities"))
        assertThat(countArtists).isGreaterThan(2_700_000)

        val countArtistCredits = getCountFiles(OutputDirectory.resolve("artistCreditEntities"))
        assertThat(countArtistCredits).isGreaterThan(3_480_000)
    }


    private fun getCountFiles(directory: Path): Int =
        ProcessBuilder("sh", "-c", "ls -1U '${directory.absolutePathString()}' | wc -l").start()
            .inputStream.bufferedReader().readLine().toInt()

}