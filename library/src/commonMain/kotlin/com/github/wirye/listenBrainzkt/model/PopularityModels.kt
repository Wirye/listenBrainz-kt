package com.github.wirye.listenBrainzkt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TopRecording(
    @SerialName("recording_mbid") val recordingMbid: String,
    @SerialName("recording_name") val recordingName: String? = null,
    @SerialName("artist_mbids") val artistMbids: List<String> = emptyList(),
    @SerialName("artist_name") val artistName: String? = null,
    /** Миллисекунды */
    val length: Long? = null,
    @SerialName("release_mbid") val releaseMbid: String? = null,
    @SerialName("release_name") val releaseName: String? = null,
    /** id картинки в Cover Art Archive */
    @SerialName("caa_id") val caaId: Long? = null,
    @SerialName("caa_release_mbid") val caaReleaseMbid: String? = null,
    @SerialName("total_listen_count") val totalListenCount: Long? = null,
    @SerialName("total_user_count") val totalUserCount: Long? = null,
)

@Serializable
data class TopReleaseGroup(
    @SerialName("release_group_mbid") val releaseGroupMbid: String,
    @SerialName("release_group") val releaseGroup: ReleaseGroupInfo? = null,
    val artist: TopReleaseGroupArtist? = null,
    @SerialName("total_listen_count") val totalListenCount: Long? = null,
    @SerialName("total_user_count") val totalUserCount: Long? = null,
)

@Serializable
data class ReleaseGroupInfo(
    val name: String? = null,
    /** "Album", "Single", "EP"... */
    val type: String? = null,
    /** "2014-09-01", "2014-09" или "2014" */
    val date: String? = null,
    @SerialName("caa_id") val caaId: Long? = null,
    @SerialName("caa_release_mbid") val caaReleaseMbid: String? = null,
)

@Serializable
data class TopReleaseGroupArtist(
    val name: String? = null,
    val artists: List<TopArtist> = emptyList(),
)

@Serializable
data class TopArtist(
    @SerialName("artist_mbid") val artistMbid: String? = null,
    @SerialName("artist_credit_name") val creditName: String? = null,
    @SerialName("join_phrase") val joinPhrase: String? = null,
)

/** Обложка нужного размера (250, 500 или 1200) или null, если ListenBrainz её не знает. */
fun coverArtUrl(caaReleaseMbid: String?, caaId: Long?, size: Int = 500): String? =
    if (caaReleaseMbid == null || caaId == null) null
    else "https://coverartarchive.org/release/$caaReleaseMbid/$caaId-$size.jpg"
