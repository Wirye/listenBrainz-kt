package com.github.wirye.listenBrainzkt.api

import com.github.wirye.listenBrainzkt.model.RecordingMetadata
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter

private const val MAX_RECORDINGS = 50

class MetadataApi internal constructor(
    private val httpClient: HttpClient,
    private val tokenProvider: (suspend () -> String?)?,
) {
    /**
     * Названия, артисты и обложки сразу для многих записей: радио отдаёт только MBID.
     * Записей, которых ListenBrainz не знает, в ответе не будет.
     *
     * @param recordingMbids не больше 50 за раз
     */
    suspend fun getRecordings(recordingMbids: Collection<String>): Result<Map<String, RecordingMetadata>> = resultOf {
        require(recordingMbids.size in 1..MAX_RECORDINGS) { "нужно от 1 до $MAX_RECORDINGS записей" }

        httpClient.getChecked("$BASE_URL/metadata/recording/", tokenProvider) {
            parameter("recording_mbids", recordingMbids.joinToString(","))
            parameter("inc", "artist release")
        }.body<Map<String, RecordingMetadata>>()
    }
}
