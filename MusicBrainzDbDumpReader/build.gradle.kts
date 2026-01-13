plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinxSerialization)
}


ext["customArtifactId"] = "music-brainz-db-dump-reader"
ext["projectDescription"] = "Reads a MusicBrainz DB dump (https://musicbrainz.org/doc/MusicBrainz_Database/Download) without having to restore it to a Postgres db"


kotlin {
    jvmToolchain(21)

    compilerOptions {
        javaParameters = true
    }
}


dependencies {
    implementation(libs.duckDb)
    implementation(libs.fastcsv)
    implementation(libs.jackson.kotlin)
    implementation(libs.jackson.dateTime)
    implementation(libs.commonsCompress)

    implementation(libs.kotlinx.serialization.protobuf)

    implementation(libs.stopwatch)

    implementation(libs.klf)


    testImplementation(libs.kotlin.test)
    testImplementation(libs.assertk)

    testImplementation(libs.logback)
}


if (File(projectDir, "../gradle/scripts/publish-dankito.gradle.kts").exists()) {
    apply(from = "../gradle/scripts/publish-dankito.gradle.kts")
}