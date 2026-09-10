package com.example.myapplication.model

import android.util.Log
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val fastApi: FastApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FastApiService::class.java)
    }

    val spotifyApi: SpotifyApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.spotify.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpotifyApiService::class.java)
    }


    val spotifyAuthApi: SpotifyAuthService by lazy {
        Retrofit.Builder()
            .baseUrl("https://accounts.spotify.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpotifyAuthService::class.java)
    }

    val tetrisApi: TetrisApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TetrisApiService::class.java)
    }
}

class MusicRepository {

    suspend fun obtenerMisPlaylistsDeSpotify(token: String): List<Playlist> {
        val playlistsReales = mutableListOf<Playlist>()

        try {
            val respuesta = RetrofitClient.spotifyApi.obtenerMisPlaylists("Bearer $token")
            if (respuesta.isSuccessful) {
                respuesta.body()?.items?.forEach { spotifyList ->
                    val imagenUrl = spotifyList.images?.firstOrNull()?.url ?: ""
                    val creadorNombre = spotifyList.owner?.display_name ?: "Desconocido"
                    val totalPistas = spotifyList.tracks?.total ?: 0

                    playlistsReales.add(
                        Playlist(
                            id = spotifyList.id,
                            nombre = spotifyList.name,
                            creador = creadorNombre,
                            cantidadPistas = totalPistas,
                            portadaUrl = imagenUrl,
                            origen = OrigenPista.SPOTIFY
                        )
                    )
                }
            } else {
                val errorStr = respuesta.errorBody()?.string() ?: ""
                Log.w("SPOTIFY_ERROR", "Aviso respuesta Spotify (${respuesta.code()}): $errorStr")
            }
        } catch (e: Exception) {
            Log.e("SPOTIFY_ERROR", "Error conectando a Spotify: ${e.message}", e)
        }

        return playlistsReales
    }

    suspend fun obtenerMisPlaylistsDeYouTube(token: String): List<Playlist> {
        return emptyList()
    }
    suspend fun obtenerPistas(token: String, playlistId: String): List<Pista> {
        try {
            Log.d("SPOTIFY_DEBUG", "Obteniendo canciones para playlistId: $playlistId")
            val respuesta = RetrofitClient.spotifyApi.obtenerCancionesPlaylist("Bearer $token", playlistId)

            if (respuesta.isSuccessful) {
                val body = respuesta.body()
                val pistas = body?.items?.mapIndexedNotNull { index, item ->
                    val track = item.track ?: item.item ?: return@mapIndexedNotNull null
                    val trackId = track.id ?: "track_$index"
                    Pista(
                        id = trackId,
                        titulo = track.name ?: track.title ?: "Sin título",
                        artista = track.artists?.firstOrNull()?.name ?: "Desconocido",
                        portadaUrl = track.album?.images?.firstOrNull()?.url ?: "",
                        origen = OrigenPista.SPOTIFY,
                        previewUrl = track.preview_url
                    )
                } ?: emptyList()

                if (pistas.isNotEmpty()) return pistas
            } else {
                Log.e("SPOTIFY_ERROR", "Error /playlists/$playlistId/tracks (${respuesta.code()}): ${respuesta.errorBody()?.string()}")
            }

            Log.w("SPOTIFY_DEBUG", "Intentando endpoint secundario /playlists/$playlistId")
            val respuestaDetalle = RetrofitClient.spotifyApi.obtenerDetallePlaylist("Bearer $token", playlistId)

            if (respuestaDetalle.isSuccessful) {
                val bodyDetalle = respuestaDetalle.body()
                val pistas = bodyDetalle?.tracks?.items?.mapIndexedNotNull { index, item ->
                    val track = item.track ?: item.item ?: return@mapIndexedNotNull null
                    val trackId = track.id ?: "track_$index"
                    Pista(
                        id = trackId,
                        titulo = track.name ?: track.title ?: "Sin título",
                        artista = track.artists?.firstOrNull()?.name ?: "Desconocido",
                        portadaUrl = track.album?.images?.firstOrNull()?.url ?: "",
                        origen = OrigenPista.SPOTIFY,
                        previewUrl = track.preview_url
                    )
                } ?: emptyList()

                if (pistas.isNotEmpty()) return pistas
            } else {
                Log.e("SPOTIFY_ERROR", "Error /playlists/$playlistId (${respuestaDetalle.code()}): ${respuestaDetalle.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Log.e("SPOTIFY_ERROR", "Excepción al obtener canciones de la playlist $playlistId: ${e.message}", e)
        }

        // Si Spotify responde 403 Forbidden o no devuelve canciones, usar top canciones/guardadas/recientes como fallback
        Log.w("SPOTIFY_DEBUG", "Playlist $playlistId restringida (403). Cargando fallback de canciones...")
        val topTracks = obtenerTopCancionesUsuario(token)
        if (topTracks.isNotEmpty()) return topTracks

        val meGusta = obtenerCancionesGuardadas(token)
        if (meGusta.isNotEmpty()) return meGusta

        val recientes = obtenerRecientementeEscuchado(token)
        if (recientes.isNotEmpty()) return recientes

        return emptyList()
    }

    suspend fun obtenerTopCancionesUsuario(token: String): List<Pista> {
        return try {
            val respuesta = RetrofitClient.spotifyApi.obtenerTopCancionesUsuario("Bearer $token")
            if (respuesta.isSuccessful) {
                respuesta.body()?.items?.mapIndexedNotNull { index, item ->
                    val track = item.track ?: item.item ?: return@mapIndexedNotNull null
                    val trackId = track.id ?: "top_$index"
                    Pista(
                        id = trackId,
                        titulo = track.name ?: track.title ?: "Sin título",
                        artista = track.artists?.firstOrNull()?.name ?: "Desconocido",
                        portadaUrl = track.album?.images?.firstOrNull()?.url ?: "",
                        origen = OrigenPista.SPOTIFY,
                        previewUrl = track.preview_url
                    )
                } ?: emptyList()
            } else {
                Log.e("SPOTIFY_ERROR", "Error /me/top/tracks (${respuesta.code()}): ${respuesta.errorBody()?.string()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("SPOTIFY_ERROR", "Excepción /me/top/tracks: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun obtenerCancionesGuardadas(token: String): List<Pista> {
        val todasLasCanciones = mutableListOf<Pista>()
        var offset = 0
        val limit = 1000
        var hayMas = true

        try {
            while (hayMas && offset < 500) {
                val respuesta = RetrofitClient.spotifyApi.obtenerCancionesGuardadas("Bearer $token", limit = limit, offset = offset)
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    val items = respuesta.body()!!.items
                    if (!items.isNullOrEmpty()) {
                        val paginaPistas = items.mapIndexedNotNull { index, item ->
                            val track = item.track ?: item.item ?: return@mapIndexedNotNull null
                            val trackId = track.id ?: "saved_${offset + index}"
                            Pista(
                                id = trackId,
                                titulo = track.name ?: track.title ?: "Sin título",
                                artista = track.artists?.firstOrNull()?.name ?: "Desconocido",
                                portadaUrl = track.album?.images?.firstOrNull()?.url ?: "",
                                origen = OrigenPista.SPOTIFY,
                                previewUrl = track.preview_url
                            )
                        }
                        todasLasCanciones.addAll(paginaPistas)
                        if (items.size < limit) {
                            hayMas = false
                        } else {
                            offset += limit
                        }
                    } else {
                        hayMas = false
                    }
                } else {
                    Log.e("SPOTIFY_ERROR", "Error /me/tracks (${respuesta.code()}): ${respuesta.errorBody()?.string()}")
                    hayMas = false
                }
            }
            Log.d("SPOTIFY_DEBUG", "Total de canciones guardadas (Me Gusta) recuperadas: ${todasLasCanciones.size}")
        } catch (e: Exception) {
            Log.e("SPOTIFY_ERROR", "Excepción /me/tracks: ${e.message}", e)
        }

        return todasLasCanciones
    }

    suspend fun obtenerRecientementeEscuchado(token: String): List<Pista> {
        return try {
            val respuesta = RetrofitClient.spotifyApi.obtenerRecientementeEscuchado("Bearer $token")
            if (respuesta.isSuccessful) {
                respuesta.body()?.items?.mapIndexedNotNull { index, item ->
                    val track = item.track ?: item.item ?: return@mapIndexedNotNull null
                    val trackId = track.id ?: "recent_$index"
                    Pista(
                        id = trackId,
                        titulo = track.name ?: track.title ?: "Sin título",
                        artista = track.artists?.firstOrNull()?.name ?: "Desconocido",
                        portadaUrl = track.album?.images?.firstOrNull()?.url ?: "",
                        origen = OrigenPista.SPOTIFY,
                        previewUrl = track.preview_url
                    )
                } ?: emptyList()
            } else {
                Log.e("SPOTIFY_ERROR", "Error /recently-played (${respuesta.code()}): ${respuesta.errorBody()?.string()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("SPOTIFY_ERROR", "Excepción /recently-played: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun obtenerDetalleCancion(token: String, trackId: String): Pista? {
        return try {
            val respuesta = RetrofitClient.spotifyApi.obtenerDetalleCancion("Bearer $token", trackId)
            if (respuesta.isSuccessful) {
                val track = respuesta.body() ?: return null
                Pista(
                    id = track.id ?: trackId,
                    titulo = track.name ?: track.title ?: "Sin título",
                    artista = track.artists?.firstOrNull()?.name ?: "Desconocido",
                    portadaUrl = track.album?.images?.firstOrNull()?.url ?: "",
                    origen = OrigenPista.SPOTIFY,
                    previewUrl = track.preview_url
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun activarDispositivoAutomaticamente(token: String): String? {
        return try {
            val resp = RetrofitClient.spotifyApi.obtenerDispositivos("Bearer $token")
            if (resp.isSuccessful) {
                val devices = resp.body()?.devices
                val activeDev = devices?.find { it.is_active == true }?.id
                if (activeDev != null) return activeDev

                val firstDev = devices?.firstOrNull()?.id
                if (firstDev != null) {
                    val transfer = RetrofitClient.spotifyApi.transferirReproduccion(
                        "Bearer $token",
                        SpotifyTransferPlayRequest(device_ids = listOf(firstDev), play = true)
                    )
                    if (transfer.isSuccessful) {
                        Log.d("SPOTIFY_DEBUG", "Dispositivo activado con éxito: $firstDev")
                        return firstDev
                    }
                }
            }
            null
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Excepción activando dispositivo: ${e.message}")
            null
        }
    }

    suspend fun reproducirPistaEnSpotify(token: String, trackId: String, deviceId: String? = null): Boolean {
        return try {
            val targetDev = deviceId ?: activarDispositivoAutomaticamente(token)
            val uri = "spotify:track:$trackId"
            val body = SpotifyPlayRequest(uris = listOf(uri))
            val respuesta = RetrofitClient.spotifyApi.reproducirEnSpotify("Bearer $token", targetDev, body)
            if (respuesta.isSuccessful) {
                Log.d("SPOTIFY_DEBUG", "Comando de reproducción enviado a Spotify con éxito (targetDev: $targetDev)")
                true
            } else {
                Log.d("SPOTIFY_DEBUG", "Aviso en reproducción Spotify (${respuesta.code()}): ${respuesta.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            Log.d("SPOTIFY_DEBUG", "Aviso conectando a reproductor Spotify: ${e.message}")
            false
        }
    }

    suspend fun pausarPistaEnSpotify(token: String, deviceId: String? = null): Boolean {
        return try {
            val respuesta = RetrofitClient.spotifyApi.pausarEnSpotify("Bearer $token", deviceId)
            respuesta.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun siguientePistaEnSpotify(token: String, deviceId: String? = null): Boolean {
        return try {
            val respuesta = RetrofitClient.spotifyApi.siguienteEnSpotify("Bearer $token", deviceId)
            respuesta.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun anteriorPistaEnSpotify(token: String, deviceId: String? = null): Boolean {
        return try {
            val respuesta = RetrofitClient.spotifyApi.anteriorEnSpotify("Bearer $token", deviceId)
            respuesta.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun cambiarAleatorioEnSpotify(token: String, state: Boolean, deviceId: String? = null): Boolean {
        return try {
            val respuesta = RetrofitClient.spotifyApi.cambiarAleatorioEnSpotify("Bearer $token", state, deviceId)
            respuesta.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun cambiarBucleEnSpotify(token: String, state: String, deviceId: String? = null): Boolean {
        return try {
            val respuesta = RetrofitClient.spotifyApi.cambiarBucleEnSpotify("Bearer $token", state, deviceId)
            respuesta.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun buscarPosicionEnSpotify(token: String, positionMs: Long, deviceId: String? = null): Boolean {
        return try {
            val respuesta = RetrofitClient.spotifyApi.buscarPosicionEnSpotify("Bearer $token", positionMs, deviceId)
            respuesta.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun resolverAudioUrl(artista: String, titulo: String, previewUrlOriginal: String?): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        if (!previewUrlOriginal.isNullOrEmpty()) return@withContext previewUrlOriginal

        try {
            val query = java.net.URLEncoder.encode("$artista $titulo", "UTF-8")
            val url = "https://itunes.apple.com/search?term=$query&media=music&entity=song&limit=1"
            val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()

            if (connection.responseCode == 200) {
                val requestText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = org.json.JSONObject(requestText)
                val results = json.optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val trackObj = results.getJSONObject(0)
                    val audioUrl = trackObj.optString("previewUrl")
                    Log.d("SPOTIFY_DEBUG", "Audio URL resuelto para $titulo: $audioUrl")
                    return@withContext if (!audioUrl.isNullOrEmpty() && audioUrl != "null") audioUrl else null
                }
            }
            null
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Excepción resolviendo audio URL: ${e.message}", e)
            null
        }
    }
}
