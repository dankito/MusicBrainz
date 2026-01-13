
allprojects {
    group = "net.dankito.music.musicbrainz"
    version = "1.0.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }


    ext["sourceCodeRepositoryBaseUrl"] = "github.com/dankito/MusicBrainz"
    ext["projectInceptionYear"] = "2025"
}



val versionFile = file("MusicBrainzRestAPI/src/commonMain/kotlin/net/dankito/music/musicbrainz/restapi/ProjectVersion.kt")
//val readme = file("README.md")

gradle.taskGraph.whenReady {
    updateVersion()
}

fun updateVersion(version: String = project.version.toString()) {
    val fileContent = versionFile.readText()
    val updatedContent = fileContent
        .replace(Regex("""(const val VersionString = ")[^"]*""""), "$1$version\"")
    versionFile.writeText(updatedContent)

//    val updatedReadmeContent = readme.readText()
//        .replace(Regex("""(implementation\("net\.codinux\.jackson:kotlinx-datetime-jackson-module:)[^"]*""""), "$1$version\"")
//    readme.writeText(updatedReadmeContent)
}