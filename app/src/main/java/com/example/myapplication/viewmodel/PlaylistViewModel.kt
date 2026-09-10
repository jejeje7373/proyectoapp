package com.example.myapplication.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.AddTrackToPlaylistRequest
import com.example.myapplication.model.CreatePlaylistRequest
import com.example.myapplication.model.DownloadManagerHelper
import com.example.myapplication.model.MusicRepository
import com.example.myapplication.model.OrigenPista
import com.example.myapplication.model.Pista
import com.example.myapplication.model.Playlist
import com.example.myapplication.model.RetrofitClient
import com.example.myapplication.model.ServerWakeUpManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PlaylistViewModel : ViewModel() {

    private val repository = MusicRepository()

    var customPlaylists by mutableStateOf<List<Playlist>>(emptyList())
        private set

    var customPlaylistTracksMap by mutableStateOf<Map<String, List<Pista>>>(emptyMap())
        private set

    var customTrackCoversMap by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    var cancionesPlaylist by mutableStateOf<List<Pista>>(emptyList())
        internal set

    var cancionesDescargadas by mutableStateOf<List<Pista>>(emptyList())
        private set

    var serverStatusText by mutableStateOf<String?>(null)
        private set

    var downloadProgress by mutableStateOf(0f)
        private set

    var downloadStatusText by mutableStateOf<String?>(null)
        private set

    var trackParaDescargarFormatos by mutableStateOf<Pista?>(null)

    fun abrirDialogoFormatos(pista: Pista) {
        trackParaDescargarFormatos = pista
    }

    fun cerrarDialogoFormatos() {
        trackParaDescargarFormatos = null
    }

    fun verificarYDespertarServidor() {
        viewModelScope.launch {
            ServerWakeUpManager.asegurarServidorActivo { status ->
                serverStatusText = status
            }
        }
    }

    fun cargarPlaylistsUsuarioBackend(userEmail: String) {
        val email = if (userEmail.contains("@")) userEmail else "$userEmail@spotify.com"
        viewModelScope.launch {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.obtenerPlaylistsUsuarioBackend(email)
                }
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    val backendPls = respuesta.body()!!.map { plResponse ->
                        Playlist(
                            id = plResponse.id,
                            nombre = plResponse.name,
                            creador = plResponse.user_email.substringBefore("@"),
                            cantidadPistas = plResponse.tracks_count,
                            portadaUrl = "",
                            origen = OrigenPista.SPOTIFY
                        )
                    }
                    if (backendPls.isNotEmpty()) {
                        customPlaylists = backendPls
                    }
                    Log.d("SPOTIFY_DEBUG", "Playlists persistentes de backend cargadas: ${backendPls.size}")
                }
            } catch (e: Exception) {
                Log.e("SPOTIFY_DEBUG", "Aviso cargando playlists de backend: ${e.message}")
            }
        }
    }

    fun cargarCancionesPlaylist(playlistId: String, cancionesMeGustaFallback: List<Pista> = emptyList(), tokenActual: String = "") {
        if (playlistId == "me_gusta_playlist" || playlistId == "me_gusta") {
            cancionesPlaylist = if (cancionesMeGustaFallback.isNotEmpty()) cancionesMeGustaFallback else cancionesDescargadas
            return
        }

        viewModelScope.launch {
            try {
                val resp = withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.obtenerDetallePlaylistBackend(playlistId)
                }
                if (resp.isSuccessful && resp.body() != null) {
                    val tracksBackend = resp.body()!!.tracks.map { item ->
                        val ext = if (item.source_url.endsWith(".wav", ignoreCase = true)) "wav" else "mp3"
                        Pista(
                            id = "backend_tr_${item.id}",
                            titulo = item.title,
                            artista = if (item.artist.isNullOrBlank()) "Convertidor • ${ext.uppercase()}" else item.artist,
                            portadaUrl = item.thumbnail ?: "",
                            origen = OrigenPista.SPOTIFY,
                            previewUrl = item.source_url,
                            fileId = "track_${item.id}.$ext",
                            formatoOriginal = ext
                        )
                    }
                    cancionesPlaylist = tracksBackend
                    Log.d("SPOTIFY_DEBUG", "Tracks de playlist $playlistId cargados de backend: ${tracksBackend.size}")
                    return@launch
                }
            } catch (e: Exception) {
                Log.w("SPOTIFY_DEBUG", "Aviso cargando playlist de backend: ${e.message}")
            }

            val customTracks = customPlaylistTracksMap[playlistId] ?: emptyList()
            if (customTracks.isNotEmpty()) {
                cancionesPlaylist = customTracks
            } else if (tokenActual.isNotEmpty()) {
                try {
                    val canciones = repository.obtenerPistas(tokenActual, playlistId)
                    if (canciones.isNotEmpty()) cancionesPlaylist = canciones
                } catch (e: Exception) {
                    Log.e("SPOTIFY_DEBUG", "Aviso cargando playlist Spotify: ${e.message}")
                }
            }
        }
    }

    fun agregarCancionDescargadaAPlaylist(playlistId: String, pista: Pista, userEmail: String) {
        viewModelScope.launch {
            try {
                val req = AddTrackToPlaylistRequest(
                    title = pista.titulo,
                    artist = pista.artista,
                    source_url = pista.previewUrl ?: "",
                    thumbnail = pista.portadaUrl
                )
                val resp = withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.agregarTrackAPlaylistBackend(playlistId, req)
                }
                if (resp.isSuccessful) {
                    cargarCancionesPlaylist(playlistId)
                    cargarPlaylistsUsuarioBackend(userEmail)
                } else {
                    val listaExistente = customPlaylistTracksMap[playlistId] ?: emptyList()
                    if (listaExistente.none { it.id == pista.id }) {
                        val nuevaLista = listaExistente + pista
                        customPlaylistTracksMap = customPlaylistTracksMap + (playlistId to nuevaLista)
                        cancionesPlaylist = nuevaLista
                    }
                }
            } catch (e: Exception) {
                val listaExistente = customPlaylistTracksMap[playlistId] ?: emptyList()
                if (listaExistente.none { it.id == pista.id }) {
                    val nuevaLista = listaExistente + pista
                    customPlaylistTracksMap = customPlaylistTracksMap + (playlistId to nuevaLista)
                    cancionesPlaylist = nuevaLista
                }
            }
        }
    }

    fun cargarMusicaDescargada(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val listaArchivos = mutableListOf<File>()

                val musicDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_MUSIC)
                if (musicDir.exists() && musicDir.isDirectory) {
                    musicDir.listFiles { _, name ->
                        (name.endsWith(".mp3", ignoreCase = true) ||
                         name.endsWith(".m4a", ignoreCase = true) ||
                         name.endsWith(".wav", ignoreCase = true) ||
                         name.endsWith(".flac", ignoreCase = true) ||
                         name.endsWith(".aac", ignoreCase = true) ||
                         name.endsWith(".ogg", ignoreCase = true)) &&
                        !name.startsWith("fastapi_song_") &&
                        !name.startsWith("yt_song_")
                    }?.let { listaArchivos.addAll(it) }
                }

                val listaLocal = listaArchivos.distinctBy { it.name }.map { file ->
                    val cleanFileName = DownloadManagerHelper.limpiarNombreArchivo(file.name)
                    val titleOnly = cleanFileName.substringBeforeLast(".")
                    val extLower = file.extension.lowercase().ifBlank { "mp3" }
                    val extUpper = extLower.uppercase()
                    val trackId = "local_${file.name}"
                    val portadaGuardada = customTrackCoversMap[trackId]?.takeIf { it.isNotEmpty() } ?: DEFAULT_COVER_URL

                    Pista(
                        id = trackId,
                        titulo = titleOnly,
                        artista = "Convertidor • $extUpper",
                        portadaUrl = portadaGuardada,
                        origen = OrigenPista.SPOTIFY,
                        previewUrl = file.absolutePath,
                        fileId = file.name,
                        formatoOriginal = extLower
                    )
                }

                withContext(Dispatchers.Main) {
                    cancionesDescargadas = listaLocal
                }
            } catch (e: Exception) {
                Log.e("SPOTIFY_DEBUG", "Error cargando música descargada: ${e.message}")
            }
        }
    }

    fun cambiarPortadaCancionDescargada(trackId: String, nuevaPortadaUrl: String) {
        customTrackCoversMap = customTrackCoversMap + (trackId to nuevaPortadaUrl)

        cancionesDescargadas = cancionesDescargadas.map { pista ->
            if (pista.id == trackId) pista.copy(portadaUrl = nuevaPortadaUrl) else pista
        }

        cancionesPlaylist = cancionesPlaylist.map { pista ->
            if (pista.id == trackId) pista.copy(portadaUrl = nuevaPortadaUrl) else pista
        }
    }

    fun crearNuevaPlaylist(nombre: String, userEmail: String) {
        if (nombre.isBlank()) return
        val email = if (userEmail.contains("@")) userEmail else "$userEmail@spotify.com"
        viewModelScope.launch {
            try {
                val req = CreatePlaylistRequest(user_email = email, name = nombre)
                val resp = withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.crearPlaylistBackend(req)
                }
                if (resp.isSuccessful) {
                    cargarPlaylistsUsuarioBackend(email)
                } else {
                    val nuevaPl = Playlist(
                        id = "custom_pl_${System.currentTimeMillis()}",
                        nombre = nombre,
                        creador = userEmail.substringBefore("@"),
                        cantidadPistas = 0,
                        portadaUrl = "",
                        origen = OrigenPista.SPOTIFY
                    )
                    customPlaylists = customPlaylists + nuevaPl
                }
            } catch (e: Exception) {
                val nuevaPl = Playlist(
                    id = "custom_pl_${System.currentTimeMillis()}",
                    nombre = nombre,
                    creador = userEmail.substringBefore("@"),
                    cantidadPistas = 0,
                    portadaUrl = "",
                    origen = OrigenPista.SPOTIFY
                )
                customPlaylists = customPlaylists + nuevaPl
            }
        }
    }

    fun crearYGuardarEnNuevaPlaylist(nombre: String, pista: Pista, userEmail: String) {
        if (nombre.isBlank()) return
        val email = if (userEmail.contains("@")) userEmail else "$userEmail@spotify.com"
        viewModelScope.launch {
            try {
                val req = CreatePlaylistRequest(user_email = email, name = nombre)
                val resp = withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.crearPlaylistBackend(req)
                }
                if (resp.isSuccessful && resp.body() != null) {
                    val plId = resp.body()!!.id
                    agregarCancionDescargadaAPlaylist(plId, pista, userEmail)
                    cargarPlaylistsUsuarioBackend(userEmail)
                } else {
                    val playlistId = "custom_pl_${System.currentTimeMillis()}"
                    val nuevaPl = Playlist(
                        id = playlistId,
                        nombre = nombre,
                        creador = userEmail.substringBefore("@"),
                        cantidadPistas = 1,
                        portadaUrl = pista.portadaUrl,
                        origen = OrigenPista.SPOTIFY
                    )
                    customPlaylists = customPlaylists + nuevaPl
                    customPlaylistTracksMap = customPlaylistTracksMap + (playlistId to listOf(pista))
                }
            } catch (e: Exception) {
                val playlistId = "custom_pl_${System.currentTimeMillis()}"
                val nuevaPl = Playlist(
                    id = playlistId,
                    nombre = nombre,
                    creador = userEmail.substringBefore("@"),
                    cantidadPistas = 1,
                    portadaUrl = pista.portadaUrl,
                    origen = OrigenPista.SPOTIFY
                )
                customPlaylists = customPlaylists + nuevaPl
                customPlaylistTracksMap = customPlaylistTracksMap + (playlistId to listOf(pista))
            }
        }
    }

    fun eliminarPlaylist(playlistId: String) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.eliminarPlaylistBackend(playlistId)
                }
            } catch (e: Exception) {
                Log.e("SPOTIFY_DEBUG", "Error eliminando playlist backend: ${e.message}")
            }
            customPlaylists = customPlaylists.filter { it.id != playlistId }
        }
    }

    fun eliminarTrackDePlaylist(playlistId: String, trackIdInt: Int) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.fastApi.eliminarTrackDePlaylistBackend(playlistId, trackIdInt)
                }
                cargarCancionesPlaylist(playlistId)
            } catch (e: Exception) {
                Log.e("SPOTIFY_DEBUG", "Error eliminando track de playlist backend: ${e.message}")
            }
        }
    }

    fun iniciarDescargaConFormato(context: Context, pista: Pista, formato: String, calidad: String = "high") {
        cerrarDialogoFormatos()
        viewModelScope.launch {
            val sourceUrl = if (!pista.previewUrl.isNullOrEmpty()) pista.previewUrl else "https://www.youtube.com/results?search_query=${pista.artista}+${pista.titulo}"
            DownloadManagerHelper.iniciarProcesoDescarga(
                context = context,
                sourceUrl = sourceUrl,
                formato = formato,
                calidad = calidad
            ) { estadoMsg, progreso ->
                downloadStatusText = estadoMsg
                downloadProgress = progreso
            }
        }
    }

    fun editarPlaylist(playlistId: String, nuevoNombre: String, nuevaPortadaUrl: String) {
        customPlaylists = customPlaylists.map { pl ->
            if (pl.id == playlistId) {
                pl.copy(
                    nombre = if (nuevoNombre.isNotBlank()) nuevoNombre else pl.nombre,
                    portadaUrl = nuevaPortadaUrl
                )
            } else {
                pl
            }
        }
    }
}
