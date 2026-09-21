package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.Pista
import com.example.myapplication.model.Playlist

class SpotifyViewModel : ViewModel() {

    // ViewModels Especializados
    val playbackViewModel = PlaybackViewModel()
    val authViewModel = SpotifyAuthViewModel()
    val playlistViewModel = PlaylistViewModel()

    // --- Delegación de PlaybackViewModel ---
    val pistaActual: Pista? get() = playbackViewModel.pistaActual
    val estaReproduciendo: Boolean get() = playbackViewModel.estaReproduciendo
    val esAleatorio: Boolean get() = playbackViewModel.esAleatorio
    val modoBucle: ModoBucle get() = playbackViewModel.modoBucle
    val isSongLoading: Boolean get() = playbackViewModel.isSongLoading
    val formatoPreferido: String get() = playbackViewModel.formatoPreferido

    fun guardarFormatoPreferido(context: Context, nuevoFormato: String) =
        playbackViewModel.guardarFormatoPreferido(context, nuevoFormato)

    fun cargarFormatoPreferido(context: Context) =
        playbackViewModel.cargarFormatoPreferido(context)

    fun alternarAleatorio() = playbackViewModel.alternarAleatorio()

    fun alternarBucle(context: Context? = null) = playbackViewModel.alternarBucle(context)

    fun reproducirPista(pista: Pista, context: Context? = null, listaOrigen: List<Pista>? = null) {
        playbackViewModel.reproducirPista(pista, context, listaOrigen) { nuevaLista ->
            playlistViewModel.cancionesPlaylist = nuevaLista
        }
    }

    fun alternarReproduccion(context: Context? = null) =
        playbackViewModel.alternarReproduccion(context)

    fun siguienteCancion(context: Context? = null) =
        playbackViewModel.siguienteCancion(context, playlistViewModel.cancionesPlaylist.ifEmpty { authViewModel.cancionesMeGusta })

    fun anteriorCancion(context: Context? = null) =
        playbackViewModel.anteriorCancion(context, playlistViewModel.cancionesPlaylist.ifEmpty { authViewModel.cancionesMeGusta })

    fun agregarComoSiguienteEnFila(pista: Pista) =
        playbackViewModel.agregarComoSiguienteEnFila(
            pista,
            playlistViewModel.cancionesPlaylist.ifEmpty { authViewModel.cancionesMeGusta }
        ) { nuevaLista ->
            playlistViewModel.cancionesPlaylist = nuevaLista
        }

    // --- Delegación de SpotifyAuthViewModel ---
    val playlistsSpotify: List<Playlist> get() = authViewModel.playlistsSpotify
    val cancionesMeGusta: List<Pista> get() = authViewModel.cancionesMeGusta
    val cancionesRecientes: List<Pista> get() = authViewModel.cancionesRecientes
    val nombreUsuarioSpotify: String get() = authViewModel.nombreUsuarioSpotify
    val tokenActual: String get() = authViewModel.tokenActual
    val refreshTokenActual: String get() = authViewModel.refreshTokenActual
    var webDeviceId: String?
        get() = authViewModel.webDeviceId
        set(value) { authViewModel.webDeviceId = value }

    val isLoading: Boolean get() = authViewModel.isLoading
    val errorMessage: String? get() = authViewModel.errorMessage
    val modoLibreActivo: Boolean get() = authViewModel.modoLibreActivo

    fun activarModoLibre(context: Context) = authViewModel.activarModoLibre(context)

    fun desactivarModoLibre(context: Context) = authViewModel.desactivarModoLibre(context)

    fun setError(mensaje: String?) = authViewModel.setError(mensaje)
    fun limpiarError() = authViewModel.setError(null)

    fun guardarTokensEnPreferences(context: Context, token: String, refreshToken: String? = null) =
        authViewModel.guardarTokensEnPreferences(context, token, refreshToken)

    fun cargarTokenGuardado(context: Context) {
        playbackViewModel.cargarFormatoPreferido(context)
        authViewModel.cargarTokenGuardado(context)
    }

    fun refrescarTokenConSpotify(context: Context, clientId: String, clientSecret: String) =
        authViewModel.refrescarTokenConSpotify(context, clientId, clientSecret)

    fun cargarPlaylists(token: String) {
        authViewModel.cargarDatosHome(token)
        playlistViewModel.cargarPlaylistsUsuarioBackend(authViewModel.nombreUsuarioSpotify)
    }

    fun cargarDatosHome(token: String) = cargarPlaylists(token)

    // --- Delegación de PlaylistViewModel ---
    val customPlaylists: List<Playlist> get() = playlistViewModel.customPlaylists
    val cancionesPlaylist: List<Pista> get() = playlistViewModel.cancionesPlaylist
    val cancionesDescargadas: List<Pista> get() = playlistViewModel.cancionesDescargadas
    val serverStatusText: String? get() = playlistViewModel.serverStatusText
    val downloadProgress: Float get() = playlistViewModel.downloadProgress
    val downloadStatusText: String? get() = playlistViewModel.downloadStatusText
    val trackParaDescargarFormatos: Pista? get() = playlistViewModel.trackParaDescargarFormatos

    fun abrirDialogoFormatos(pista: Pista) = playlistViewModel.abrirDialogoFormatos(pista)
    fun cerrarDialogoFormatos() = playlistViewModel.cerrarDialogoFormatos()

    fun verificarYDespertarServidor() = playlistViewModel.verificarYDespertarServidor()

    fun cargarPlaylistsUsuarioBackend() =
        playlistViewModel.cargarPlaylistsUsuarioBackend(authViewModel.nombreUsuarioSpotify)

    fun cargarCancionesPlaylist(playlistId: String) =
        playlistViewModel.cargarCancionesPlaylist(playlistId, authViewModel.cancionesMeGusta, authViewModel.tokenActual)

    fun agregarCancionDescargadaAPlaylist(playlistId: String, pista: Pista) =
        playlistViewModel.agregarCancionDescargadaAPlaylist(playlistId, pista, authViewModel.nombreUsuarioSpotify)

    fun cargarMusicaDescargada(context: Context) = playlistViewModel.cargarMusicaDescargada(context)

    fun cambiarPortadaCancionDescargada(trackId: String, nuevaPortadaUrl: String) =
        playlistViewModel.cambiarPortadaCancionDescargada(trackId, nuevaPortadaUrl)

    fun crearNuevaPlaylist(nombre: String) =
        playlistViewModel.crearNuevaPlaylist(nombre, authViewModel.nombreUsuarioSpotify)

    fun crearYGuardarEnNuevaPlaylist(nombre: String, pista: Pista) =
        playlistViewModel.crearYGuardarEnNuevaPlaylist(nombre, pista, authViewModel.nombreUsuarioSpotify)

    fun eliminarPlaylist(playlistId: String) = playlistViewModel.eliminarPlaylist(playlistId)

    fun eliminarTrackDePlaylist(playlistId: String, trackIdInt: Int) =
        playlistViewModel.eliminarTrackDePlaylist(playlistId, trackIdInt)

    fun iniciarDescargaConFormato(context: Context, pista: Pista, formato: String, calidad: String = "high") =
        playlistViewModel.iniciarDescargaConFormato(context, pista, formato, calidad)

    fun editarPlaylist(playlistId: String, nuevoNombre: String, nuevaPortadaUrl: String) =
        playlistViewModel.editarPlaylist(playlistId, nuevoNombre, nuevaPortadaUrl)

    override fun onCleared() {
        super.onCleared()
    }
}
