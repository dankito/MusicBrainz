package net.dankito.music.coverartarchive

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.hasSize
import assertk.assertions.isEqualByComparingTo
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isGreaterThan
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import kotlinx.coroutines.test.runTest
import net.dankito.music.coverartarchive.model.CoverArtImage
import net.dankito.music.coverartarchive.model.CoverArtResponse
import kotlin.test.Test

class CoverArtArchiveClientTest {

    companion object {
        private const val DavidBowieModernLoveSingleReleaseId = "0176dade-8f78-4367-a72b-e4ec051ecc0f"
        private const val DavidBowieModernLoveSingleReleaseId_NoCoverArt = "a5de9a1b-e413-4612-97b0-4f6b9c5dffeb"
        private const val DavidBowieModernLoveSingleReleaseGroupId = "6ce1ffbb-7347-3821-b2f8-18322010ad3e"

        private const val LordePureHeroinReleaseGroupId = "8e8a1db7-1d43-44d3-9796-fd69f12730cb"
        private const val LordePureHeroin_CD_USA_ReleaseId = "2a7efb0f-cce9-41e8-bf09-78ebef089e20"
    }


    private val underTest = CoverArtArchiveClient()


    @Test
    fun getCoverArtsForRelease_ModernLoveSingle() = runTest {
        val result = underTest.getCoverArtsForRelease(DavidBowieModernLoveSingleReleaseId)

        assertThat(result.successful).isTrue()
        assertThat(result.body is CoverArtResponse).isTrue()

        val response = result.body as CoverArtResponse
        assertThat(response.images).hasSize(1)
        assertThat(response.release).isEqualByComparingTo("http://musicbrainz.org/release/$DavidBowieModernLoveSingleReleaseId")

        val front = response.images.first()
        assertImage(front, listOf("Front"), true, url = "http://coverartarchive.org/release/0176dade-8f78-4367-a72b-e4ec051ecc0f/4733647252.jpg")
    }

    @Test
    fun getCoverArtsForRelease_ModernLoveSingle_NoCoverArt() = runTest {
        val result = underTest.getCoverArtsForRelease(DavidBowieModernLoveSingleReleaseId_NoCoverArt)

        assertThat(result.successful).isFalse()
        assertThat(result.statusCode).isEqualByComparingTo(404)
        assertThat(result.error).isNotNull()
        assertThat(result.error!!.responseBody).isNotNull()
        assertThat(result.error!!.responseBody!!).contains("No cover art found for release $DavidBowieModernLoveSingleReleaseId_NoCoverArt")
    }

    @Test
    fun getCoverArtsForRelease_MultipleImages() = runTest {
        val result = underTest.getCoverArtsForRelease(LordePureHeroin_CD_USA_ReleaseId)

        assertThat(result.successful).isTrue()
        assertThat(result.body is CoverArtResponse).isTrue()

        val response = result.body as CoverArtResponse
        assertThat(response.images).hasSize(12)
        assertThat(response.release).isEqualByComparingTo("http://musicbrainz.org/release/$LordePureHeroin_CD_USA_ReleaseId")

        val imageTypes = response.images.flatMap { it.types }.toSet()
        assertThat(imageTypes).containsExactlyInAnyOrder("Front", "Back", "Booklet", "Medium")
    }


    @Test
    fun getCoverArtsForReleaseGroup_ModernLoveSingle() = runTest {
        val result = underTest.getCoverArtsForReleaseGroup(DavidBowieModernLoveSingleReleaseGroupId)

        assertThat(result.successful).isTrue()
        assertThat(result.body is CoverArtResponse).isTrue()

        val response = result.body as CoverArtResponse
        assertThat(response.images).hasSize(1)
        assertThat(response.release).isEqualByComparingTo("http://musicbrainz.org/release/$DavidBowieModernLoveSingleReleaseId")

        val front = response.images.first()
        assertImage(front, listOf("Front"), true, url = "http://coverartarchive.org/release/0176dade-8f78-4367-a72b-e4ec051ecc0f/4733647252.jpg")
    }


    @Test
    fun getReleaseFrontCover() = runTest {
        val result = underTest.getReleaseFrontCover(DavidBowieModernLoveSingleReleaseId)

        assertThat(result.successful).isTrue()
        assertThat(result.body).isNotNull()
        assertThat(result.body!!.size).isGreaterThan(1_800_000)
    }

    @Test
    fun getReleaseBackCover() = runTest {
        val result = underTest.getReleaseBackCover(DavidBowieModernLoveSingleReleaseId)

        // there is not back cover for this single
        assertThat(result.successful).isFalse()
        assertThat(result.error?.responseBody).isNotNull()
            .contains("No back cover image found for release with identifier $DavidBowieModernLoveSingleReleaseId")
    }


    @Test
    fun getReleaseGroupFrontCover() = runTest {
        val result = underTest.getReleaseGroupFrontCover(DavidBowieModernLoveSingleReleaseGroupId)

        assertThat(result.successful).isTrue()
        assertThat(result.body!!.size).isGreaterThan(1_800_000)
    }


    private fun assertImage(image: CoverArtImage, types: List<String> = emptyList(), front: Boolean = false, back: Boolean = false, url: String) {
        assertThat(image.types).containsExactly(*types.toTypedArray())
        assertThat(image.front).isEqualByComparingTo(front)
        assertThat(image.back).isEqualByComparingTo(back)
        assertThat(image.image).isEqualTo(url)
    }

}