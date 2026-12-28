package com.github.wirye.listenBrainzkt.api

import com.github.wirye.listenBrainzkt.model.ArtistRadioRecording
import com.github.wirye.listenBrainzkt.model.RadioArtist
import com.github.wirye.listenBrainzkt.model.RadioMode
import com.github.wirye.listenBrainzkt.model.TagOperator
import com.github.wirye.listenBrainzkt.model.TagRadioRecording
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter

class RadioApi internal constructor(
    private val httpClient: HttpClient,
    private val tokenProvider: (suspend () -> String?)?,
) {
    /**
     * LB Radio по артисту: сам артист и похожие на него, у каждого несколько записей. Выбор случайный,
     * поэтому повторный запрос даёт другой набор.
     *
     * @param mode чем сложнее режим, тем дальше похожие артисты
     * @param maxSimilarArtists сколько похожих артистов вернуть; 0: только сам артист
     * @param maxRecordingsPerArtist сколько записей на артиста (может прийти меньше)
     * @param popBegin нижняя граница популярности записи, 0..100 (100: самая популярная)
     * @param popEnd верхняя граница популярности записи, 0..100
     */
    suspend fun getArtistRadio(
        seedArtistMbid: String,
        mode: RadioMode = RadioMode.EASY,
        maxSimilarArtists: Int = 10,
        maxRecordingsPerArtist: Int = 5,
        popBegin: Int = 0,
        popEnd: Int = 100,
    ): Result<List<RadioArtist>> = resultOf {
        require(maxSimilarArtists >= 0) { "maxSimilarArtists не может быть отрицательным" }
        require(maxRecordingsPerArtist > 0) { "maxRecordingsPerArtist должен быть больше 0" }
        requirePopularity(popBegin, popEnd)

        httpClient.getChecked("$BASE_URL/lb-radio/artist/$seedArtistMbid", tokenProvider) {
            parameter("mode", mode.value)
            parameter("max_similar_artists", maxSimilarArtists)
            parameter("max_recordings_per_artist", maxRecordingsPerArtist)
            parameter("pop_begin", popBegin)
            parameter("pop_end", popEnd)
        }.body<Map<String, List<ArtistRadioRecording>>>().map { (mbid, recordings) ->
            RadioArtist(
                mbid = mbid,
                name = recordings.firstNotNullOfOrNull { it.artistName },
                recordings = recordings,
            )
        }
    }

    /**
     * LB Radio по тегам MusicBrainz.
     *
     * @param tags например listOf("rock", "j-pop")
     * @param operator нужны ли записи все теги сразу или хватит одного
     * @param count сколько записей вернуть
     */
    suspend fun getTagsRadio(
        tags: List<String>,
        operator: TagOperator = TagOperator.OR,
        count: Int = 50,
        popBegin: Int = 0,
        popEnd: Int = 100,
    ): Result<List<TagRadioRecording>> = resultOf {
        require(tags.isNotEmpty() && tags.none { it.isBlank() }) { "нужен хотя бы один непустой тег" }
        require(count > 0) { "count должен быть больше 0" }
        requirePopularity(popBegin, popEnd)

        httpClient.getChecked("$BASE_URL/lb-radio/tags", tokenProvider) {
            tags.forEach { parameter("tag", it) }
            parameter("operator", operator.name)
            parameter("pop_begin", popBegin)
            parameter("pop_end", popEnd)
            parameter("count", count)
        }.body<List<TagRadioRecording>>()
    }

    private fun requirePopularity(begin: Int, end: Int) {
        require(begin in 0..100 && end in 0..100 && begin <= end) {
            "популярность задаётся от 0 до 100, начало не больше конца"
        }
    }
}
