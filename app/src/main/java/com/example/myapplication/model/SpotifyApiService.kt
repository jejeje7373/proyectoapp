package com.example.myapplication.model

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SpotifyApiService {
    @GET("v1/me/playlists")
    suspend fun obtenerMisPlaylists(
        @Header("Authorization") token: String
    ): Response<SpotifyPlaylistResponse>

    @GET("v1/playlists/{playlist_id}/tracks")
    suspend fun obtenerCancionesPlaylist(
        @Header("Authorization") token: String,
        @Path("playlist_id") playlistId: String,
        @Query("limit") limit: Int = 50
    ): Response<PlaylistTracksResponse>

    @GET("v1/me/top/tracks")
    suspend fun obtenerTopCancionesUsuario(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 50
    ): Response<PlaylistTracksResponse>

    @GET("v1/playlists/{playlist_id}")
    suspend fun obtenerDetallePlaylist(
        @Header("Authorization") token: String,
        @Path("playlist_id") playlistId: String
    ): Response<SinglePlaylistResponse>

    @GET("v1/me/tracks")
    suspend fun obtenerCancionesGuardadas(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): Response<PlaylistTracksResponse>

    @GET("v1/me/player/recently-played")
    suspend fun obtenerRecientementeEscuchado(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 20
    ): Response<PlaylistTracksResponse>

    @GET("v1/search")
    suspend fun buscarCanciones(
        @Header("Authorization") token: String,
        @Query("q") query: String,
        @Query("type") type: String = "track",
        @Query("limit") limit: Int = 20
    ): Response<SpotifySearchResponse>

    @GET("v1/tracks/{id}")
    suspend fun obtenerDetalleCancion(
        @Header("Authorization") token: String,
        @Path("id") trackId: String,
        @Query("market") market: String = "from_token"
    ): Response<SpotifyTrack>

    @GET("v1/me/player/devices")
    suspend fun obtenerDispositivos(
        @Header("Authorization") token: String
    ): Response<SpotifyDevicesResponse>

    @PUT("v1/me/player")
    suspend fun transferirReproduccion(
        @Header("Authorization") token: String,
        @Body request: SpotifyTransferPlayRequest
    ): Response<Void>

    @PUT("v1/me/player/play")
    suspend fun reproducirEnSpotify(
        @Header("Authorization") token: String,
        @Query("device_id") deviceId: String? = null,
        @Body request: SpotifyPlayRequest
    ): Response<Void>

    @PUT("v1/me/player/pause")
    suspend fun pausarEnSpotify(
        @Header("Authorization") token: String,
        @Query("device_id") deviceId: String? = null
    ): Response<Void>

    @POST("v1/me/player/next")
    suspend fun siguienteEnSpotify(
        @Header("Authorization") token: String,
        @Query("device_id") deviceId: String? = null
    ): Response<Void>

    @POST("v1/me/player/previous")
    suspend fun anteriorEnSpotify(
        @Header("Authorization") token: String,
        @Query("device_id") deviceId: String? = null
    ): Response<Void>

    @PUT("v1/me/player/shuffle")
    suspend fun cambiarAleatorioEnSpotify(
        @Header("Authorization") token: String,
        @Query("state") state: Boolean,
        @Query("device_id") deviceId: String? = null
    ): Response<Void>

    @PUT("v1/me/player/repeat")
    suspend fun cambiarBucleEnSpotify(
        @Header("Authorization") token: String,
        @Query("state") state: String,
        @Query("device_id") deviceId: String? = null
    ): Response<Void>

    @PUT("v1/me/player/seek")
    suspend fun buscarPosicionEnSpotify(
        @Header("Authorization") token: String,
        @Query("position_ms") positionMs: Long,
        @Query("device_id") deviceId: String? = null
    ): Response<Void>
}
