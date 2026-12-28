package com.github.wirye.listenBrainzkt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class RadioMode(val value: String) {
    EASY("easy"),
    MEDIUM("medium"),
    HARD("hard"),
}

enum class TagOperator { AND, OR }

@Serializable
data class ArtistRadioRecording(
    @SerialName("recording_mbid") val recordingMbid: String,
    @SerialName("similar_artist_mbid") val artistMbid: String,
    @SerialName("similar_artist_name") val artistName: String? = null,
    @SerialName("total_listen_count") val totalListenCount: Long? = null,
)

/** Артист из радио: в ответе есть и тот, по кому его запросили. */
data class RadioArtist(
    val mbid: String,
    val name: String?,
    val recordings: List<ArtistRadioRecording>,
)

@Serializable
data class TagRadioRecording(
    @SerialName("recording_mbid") val recordingMbid: String,
    /** Популярность записи, 0..1 (1: самая популярная) */
    val percent: Double? = null,
    @SerialName("tag_count") val tagCount: Int? = null,
    /** Откуда тег: "recording", "release" или "artist" */
    val source: String? = null,
)
