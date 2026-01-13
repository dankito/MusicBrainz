package net.dankito.music.musicbrainz.db.dumpreader.test

import kotlin.io.path.Path

object TestData {

    // TODO: set path to your mbdump.tar.bz2 here. As it's 6,7 GB large it's not included in this repository.
    val CoreDbDumpTarArchive = Path("build/test/testData/mbdump.tar.bz2")

    // TODO: set path to your output directory here.
     val OutputDirectory = Path("build/test/results")

}