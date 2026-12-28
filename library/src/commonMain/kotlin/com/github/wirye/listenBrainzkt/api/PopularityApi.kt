package com.github.wirye.listenBrainzkt.api

import com.github.wirye.listenBrainzkt.model.TopRecording
import com.github.wirye.listenBrainzkt.model.TopReleaseGroup
import io.ktor.client.HttpClient
import io.ktor.client.call.body

/** Без токена сервер сейчас отвечает на эти запросы 401. */
class PopularityApi internal constructor(
    private val httpClient: HttpClient,
    private val tokenProvider: (suspend () -> String?)?,
) {
    /** Записи артиста, самые прослушиваемые первыми. */
    suspend fun getTopRecordingsForArtist(artistMbid: String): Result<List<TopRecording>> = resultOf {
        httpClient.getChecked("$BASE_URL/popularity/top-recordings-for-artist/$artistMbid", tokenProvider)
            .body<List<TopRecording>>()
    }

    /** Альбомы, синглы и EP артиста, самые прослушиваемые первыми. */
    suspend fun getTopReleaseGroupsForArtist(artistMbid: String): Result<List<TopReleaseGroup>> = resultOf {
        httpClient.getChecked("$BASE_URL/popularity/top-release-groups-for-artist/$artistMbid", tokenProvider)
            .body<List<TopReleaseGroup>>()
    }
}
