package com.example.myapplication.model

data class SearchRequest(val query: String, val limit: Int = 15, val source: String = "youtube")

data class SearchResult(
    val id: String, val title: String, val artist: String,
    val duration: String? = null, val thumbnail: String? = null,
    val source_url: String, val source: String? = "youtube"
)

data class StreamInfo(
    val title: String? = null, val artist: String? = null,
    val thumbnail: String? = null, val stream_url: String
)

data class DownloadRequest(val source_url: String, val format: String = "mp3", val quality: String = "high")
data class DownloadResponse(val download_id: String)
data class DownloadStatus(val status: String, val progress: Float? = 0f, val file_id: String? = null)

data class CreatePlaylistRequest(val user_email: String, val name: String, val description: String = "")
data class PlaylistResponse(
    val id: String, val user_email: String, val name: String,
    val description: String? = "", val tracks_count: Int = 0,
    val created_at: String? = null, val updated_at: String? = null
)
data class PlaylistTrackItem(
    val id: Int, val playlist_id: String, val title: String,
    val artist: String? = "", val source_url: String,
    val duration: Int = 0, val thumbnail: String? = "", val added_at: String? = null
)
data class PlaylistDetailResponse(
    val id: String, val user_email: String, val name: String,
    val description: String? = "", val tracks_count: Int = 0,
    val tracks: List<PlaylistTrackItem> = emptyList(),
    val created_at: String? = null, val updated_at: String? = null
)
data class AddTrackToPlaylistRequest(
    val title: String, val artist: String = "", val source_url: String,
    val duration: Int = 0, val thumbnail: String = ""
)
data class MessageResponse(val message: String)

// ---------- AUTH / USER MODELS ----------
data class GoogleAuthRequest(val id_token: String)
data class UserProfileResponse(
    val email: String, val display_name: String,
    val picture_url: String? = "", val created_at: String, val last_login: String
)

// ---------- GBA SAVESTATE MODELS ----------
data class GbaSaveStateRequest(
    val user_email: String, val rom_name: String,
    val slot: Int = 0, val data_b64: String
)
data class GbaSaveStateResponse(
    val user_email: String, val rom_name: String,
    val slot: Int, val saved_at: String, val data_b64: String? = null
)
