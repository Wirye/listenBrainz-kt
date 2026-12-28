package com.github.wirye.listenBrainzkt

import com.github.wirye.listenBrainzkt.exception.ListenBrainzException
import com.github.wirye.listenBrainzkt.model.RadioMode
import com.github.wirye.listenBrainzkt.model.TagOperator
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

/** Токен берётся из переменной окружения LISTENBRAINZ_TOKEN; без неё проверяется ответ 401. */
class RealApiIntegrationTest {
    private val token: String? = System.getenv("LISTENBRAINZ_TOKEN")

    private val client = ListenBrainzClient(
        userAgent = "ListenBrainzKtLibrary/1.0.0 ( https://github.com/Wirye/listenBrainz-kt )",
        tokenProvider = { token }
    )

    // Portishead, пример из документации MusicBrainz
    private val artistMbid = "8f6bd1e4-fbe1-4f50-aa9b-94c450ec0f11"

    private fun <T> check(result: Result<T>, needsToken: Boolean = false) {
        println(">>> Result isSuccess: ${result.isSuccess}")
        println(">>> Result: $result")
        println(">>> Exception type: ${result.exceptionOrNull()?.javaClass?.simpleName}")
        println(">>> Exception message: ${result.exceptionOrNull()?.message}")

        if (needsToken && token == null) {
            assertTrue(result.exceptionOrNull() is ListenBrainzException.UnauthorizedException)
        } else {
            assertTrue(result.isSuccess)
        }
    }

    @Test
    fun `artist radio test`(): Unit = runTest {
        check(client.radio.getArtistRadio(artistMbid, mode = RadioMode.EASY, maxSimilarArtists = 5))
    }

    @Test
    fun `tags radio test`(): Unit = runTest {
        check(client.radio.getTagsRadio(listOf("rock", "pop"), operator = TagOperator.OR, count = 10))
    }

    @Test
    fun `recordings metadata test`(): Unit = runTest {
        val mbids = client.radio.getArtistRadio(artistMbid, maxSimilarArtists = 0).getOrThrow()
            .flatMap { it.recordings }.map { it.recordingMbid }
        check(client.metadata.getRecordings(mbids))
    }

    @Test
    fun `top recordings test`(): Unit = runTest {
        check(client.popularity.getTopRecordingsForArtist(artistMbid), needsToken = true)
    }

    @Test
    fun `top release groups test`(): Unit = runTest {
        check(client.popularity.getTopReleaseGroupsForArtist(artistMbid), needsToken = true)
    }

    @Test
    fun `invalid mbid test`(): Unit = runTest {
        val result = client.radio.getArtistRadio("not-a-mbid")
        println(">>> Exception message: ${result.exceptionOrNull()?.message}")
        assertTrue(result.exceptionOrNull() is ListenBrainzException.ValidationErrorException)
    }
}
