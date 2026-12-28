package com.github.wirye.listenBrainzkt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecordingMetadata(
    val recording: RecordingInfo? = null,
    val artist: RecordingArtistCredit? = null,
    val release: RecordingRelease? = null,
)

@Serializable
data class RecordingInfo(
    val name: String? = null,
    /** Миллисекунды */
    val length: Long? = null,
)

@Serializable
data class RecordingArtistCredit(
    /** Все исполнители одной строкой: "Ado feat. ..." */
    val name: String? = null,
    val artists: List<RecordingArtist> = emptyList(),
)

@Serializable
data class RecordingArtist(
    @SerialName("artist_mbid") val artistMbid: String? = null,
    val name: String? = null,
)

@Serializable
data class RecordingRelease(
    val mbid: String? = null,
    val name: String? = null,
    @SerialName("release_group_mbid") val releaseGroupMbid: String? = null,
    @SerialName("caa_id") val caaId: Long? = null,
    @SerialName("caa_release_mbid") val caaReleaseMbid: String? = null,
)
