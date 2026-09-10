package com.example.myapplication.model

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

const val BASE_URL = "http://appmusica.duckdns.org/"

interface FastApiService {

    @POST("search")
    suspend fun buscarCanciones(
        @Body request: SearchRequest
    ): Response<List<SearchResult>>

    @GET("stream-direct")
    suspend fun obtenerStreamDirecto(
        @Query("url") sourceUrl: String
    ): Response<StreamInfo>

    @POST("download")
    suspend fun iniciarDescargaServidor(
        @Body request: DownloadRequest
    ): Response<DownloadResponse>

    @GET("download/{download_id}/status")
    suspend fun consultarEstadoDescarga(
        @Path("download_id") downloadId: String
    ): Response<DownloadStatus>

    // Endpoints de Playlists Persistentes en Backend FastAPI
    @POST("playlists")
    suspend fun crearPlaylistBackend(
        @Body request: CreatePlaylistRequest
    ): Response<PlaylistResponse>

    @GET("playlists/user/{email}")
    suspend fun obtenerPlaylistsUsuarioBackend(
        @Path("email") email: String
    ): Response<List<PlaylistResponse>>

    @GET("playlists/{playlist_id}")
    suspend fun obtenerDetallePlaylistBackend(
        @Path("playlist_id") playlistId: String
    ): Response<PlaylistDetailResponse>

    @POST("playlists/{playlist_id}/tracks")
    suspend fun agregarTrackAPlaylistBackend(
        @Path("playlist_id") playlistId: String,
        @Body request: AddTrackToPlaylistRequest
    ): Response<PlaylistTrackItem>

    @retrofit2.http.DELETE("playlists/{playlist_id}/tracks/{track_id}")
    suspend fun eliminarTrackDePlaylistBackend(
        @Path("playlist_id") playlistId: String,
        @Path("track_id") trackId: Int
    ): Response<MessageResponse>

    @retrofit2.http.DELETE("playlists/{playlist_id}")
    suspend fun eliminarPlaylistBackend(
        @Path("playlist_id") playlistId: String
    ): Response<MessageResponse>
}
