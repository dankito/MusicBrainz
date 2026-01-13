package net.dankito.music.musicbrainz.db.dumpreader

import net.dankito.music.musicbrainz.db.dumpreader.core.CoreDbDumpReader
import java.io.InputStream
import java.nio.file.Path

open class MusicBrainzDbDumpReader(
    protected val coreDbDumpReader: CoreDbDumpReader = CoreDbDumpReader()
) {

    open fun readCoreDbDump(coreDbDump: InputStream, outputDirectory: Path) =
        coreDbDumpReader.readCoreDbDump(coreDbDump, outputDirectory)

}