package com.example.myapplication.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.MusicRepository
import com.example.myapplication.model.Pista
import com.example.myapplication.model.Playlist
import com.example.myapplication.model.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SpotifyAuthViewModel : ViewModel() {

    private val repository = MusicRepository()

    var playlistsSpotify by mutableStateOf<List<Playlist>>(emptyList())
        private set

    var cancionesMeGusta by mutableStateOf<List<Pista>>(emptyList())
        private set

    var cancionesRecientes by mutableStateOf<List<Pista>>(emptyList())
        private set

    var nombreUsuarioSpotify by mutableStateOf("yopooo")
        private set

    var tokenActual by mutableStateOf("")
        private set

    var refreshTokenActual by mutableStateOf("")
        private set

    var webDeviceId by mutableStateOf<String?>(null)

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun setError(mensaje: String?) {
        errorMessage = mensaje
    }

    fun guardarTokensEnPreferences(context: Context, token: String, refreshToken: String? = null) {
        tokenActual = token
        if (!refreshToken.isNullOrEmpty()) {
            refreshTokenActual = refreshToken
        }
        try {
            val prefs = context.getSharedPreferences("spotify_prefs", Context.MODE_PRIVATE)
            val editor = prefs.edit().putString("token_actual", token)
            if (!refreshToken.isNullOrEmpty()) {
                editor.putString("refresh_token_actual", refreshToken)
            }
            editor.apply()
            Log.d("SPOTIFY_DEBUG", "Tokens de Spotify guardados persistentemente.")
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error guardando tokens: ${e.message}")
        }
    }

    var modoLibreActivo by mutableStateOf(false)
        private set

    fun activarModoLibre(context: Context) {
        modoLibreActivo = true
        errorMessage = null
        try {
            val prefs = context.getSharedPreferences("spotify_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("modo_libre_activo", true).apply()
            Log.d("SPOTIFY_DEBUG", "Modo Libre activado sin Spotify.")
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error guardando modo libre: ${e.message}")
        }
    }

    fun desactivarModoLibre(context: Context) {
        modoLibreActivo = false
        try {
            val prefs = context.getSharedPreferences("spotify_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("modo_libre_activo", false).apply()
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error cambiando modo libre: ${e.message}")
        }
    }

    fun cargarTokenGuardado(context: Context) {
        try {
            val prefs = context.getSharedPreferences("spotify_prefs", Context.MODE_PRIVATE)
            val token = prefs.getString("token_actual", "") ?: ""
            val refreshToken = prefs.getString("refresh_token_actual", "") ?: ""
            modoLibreActivo = prefs.getBoolean("modo_libre_activo", false)

            if (refreshToken.isNotEmpty()) {
                refreshTokenActual = refreshToken
            }

            if (token.isNotEmpty()) {
                tokenActual = token
                cargarDatosHome(token)
            }
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error cargando token guardado: ${e.message}")
        }
    }

    fun refrescarTokenConSpotify(context: Context, clientId: String, clientSecret: String) {
        if (refreshTokenActual.isEmpty()) return
        viewModelScope.launch {
            try {
                val credentials = "$clientId:$clientSecret"
                val basicAuth = "Basic " + android.util.Base64.encodeToString(
                    credentials.toByteArray(),
                    android.util.Base64.NO_WRAP
                )
                val resp = withContext(Dispatchers.IO) {
                    RetrofitClient.spotifyAuthApi.refrescarToken(
                        headerAuth = basicAuth,
                        refreshToken = refreshTokenActual
                    )
                }
                if (resp.isSuccessful && resp.body() != null) {
                    val newToken = resp.body()!!.access_token
                    val newRefreshToken = resp.body()!!.refresh_token ?: refreshTokenActual
                    guardarTokensEnPreferences(context, newToken, newRefreshToken)
                    cargarDatosHome(newToken)
                    Log.d("SPOTIFY_DEBUG", "Token de Spotify refrescado automáticamente.")
                }
            } catch (e: Exception) {
                Log.e("SPOTIFY_DEBUG", "Error refrescando token: ${e.message}")
            }
        }
    }

    fun cargarDatosHome(token: String) {
        tokenActual = token
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null

                val meGusta = repository.obtenerCancionesGuardadas(token)
                val recientes = repository.obtenerRecientementeEscuchado(token)
                val playlists = repository.obtenerMisPlaylistsDeSpotify(token)

                cancionesMeGusta = meGusta
                cancionesRecientes = recientes
                playlistsSpotify = playlists

                val usuario = playlists.firstOrNull()?.creador?.takeIf { it.isNotBlank() } ?: "yopooo"
                nombreUsuarioSpotify = usuario

                if (cancionesMeGusta.isEmpty() && cancionesRecientes.isEmpty()) {
                    val fallbackHits = repository.obtenerPistas(token, "popular")
                    if (fallbackHits.isNotEmpty()) {
                        cancionesRecientes = fallbackHits
                    }
                }

                errorMessage = null
                Log.d("SPOTIFY_DEBUG", "Carga Home exitosa: MeGusta=${cancionesMeGusta.size}, Recientes=${cancionesRecientes.size}")
            } catch (e: Exception) {
                errorMessage = null
                Log.e("SPOTIFY_DEBUG", "Error cargando datos de Spotify: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }
}
