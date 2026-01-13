import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinxSerialization)
}


ext["customArtifactId"] = "music-brainz-rest-api"
ext["projectDescription"] = "Kotlin (Multiplatform) client for the MusicBrainz REST API (https://musicbrainz.org/doc/MusicBrainz_API)"


kotlin {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    compilerOptions {
        // suppresses compiler warning: [EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING] 'expect'/'actual' classes (including interfaces, objects, annotations, enums, and 'actual' typealiases) are in Beta.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }


    jvmToolchain(21)

    jvm()

    js {
        browser()
        nodejs()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            testTask {
                useKarma {
                    useFirefoxHeadless()
                }
            }
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "MusicBrainzRestAPI"
            isStatic = true
        }
    }


    sourceSets {
        commonMain.dependencies {
            implementation(project(":CoverArtArchiveClient"))

            implementation(libs.kotlinx.coroutines)
            implementation(libs.kotlinx.serialization.json)

            api(libs.webClientApi)
            implementation(libs.ktorWebClient)
            api(libs.kmpDateTime)
            implementation(libs.klf)
            implementation(libs.concurrentCollections)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)

            implementation(libs.assertk)
        }

        jvmTest.dependencies {
            implementation(libs.logback)
        }
    }
}


if (File(projectDir, "../gradle/scripts/publish-dankito.gradle.kts").exists()) {
    apply(from = "../gradle/scripts/publish-dankito.gradle.kts")
}