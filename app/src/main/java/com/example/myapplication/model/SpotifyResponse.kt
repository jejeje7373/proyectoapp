package com.example.myapplication.model

data class SpotifyPlaylistResponse(
    val items: List<SpotifyPlaylist>?
)

data class SpotifyPlaylist(
    val id: String,
    val name: String,
    val owner: SpotifyOwner?,
    val tracks: SpotifyTracksInfo?,
    val images: List<SpotifyImage>?
)

data class SinglePlaylistResponse(
    val id: String?,
    val name: String?,
    val tracks: PlaylistTracksResponse?
)

data class SpotifySearchResponse(
    val tracks: PlaylistTracksResponse?
)

data class SpotifyPlayRequest(
    val uris: List<String>? = null,
    val context_uri: String? = null
)

data class SpotifyDevicesResponse(
    val devices: List<SpotifyDevice>?
)

data class SpotifyDevice(
    val id: String?,
    val name: String?,
    val type: String?,
    val is_active: Boolean?,
    val is_restricted: Boolean?
)

data class SpotifyTransferPlayRequest(
    val device_ids: List<String>,
    val play: Boolean = true
)

data class SpotifyOwner(val display_name: String?)
data class SpotifyTracksInfo(val total: Int?)
data class SpotifyImage(val url: String?)

data class PlaylistTracksResponse(
    val items: List<TrackItem>?
)

data class TrackItem(
    val track: SpotifyTrack?,
    val item: SpotifyTrack?
)

data class SpotifyTrack(
    val id: String?,
    val name: String?,
    val title: String?,
    val artists: List<SpotifyArtist>?,
    val album: SpotifyAlbum?,
    val preview_url: String?
)

data class SpotifyArtist(
    val name: String?
)

data class SpotifyAlbum(
    val images: List<SpotifyImage>?
)
