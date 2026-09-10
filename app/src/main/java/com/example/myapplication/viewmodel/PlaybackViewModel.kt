package com.example.myapplication.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.AudioDownloaderManager
import com.example.myapplication.model.ExoPlayerManager
import com.example.myapplication.model.MediaNotificationHelper
import com.example.myapplication.model.Pista
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class ModoBucle {
    OFF,
    LISTA,
    CANCION
}

const val DEFAULT_COVER_URL = "android.resource://com.example.myapplication/mipmap/portada_foreground"

class PlaybackViewModel : ViewModel() {

    var pistaActual by mutableStateOf<Pista?>(null)
        private set

    var estaReproduciendo by mutableStateOf(false)
        private set

    var esAleatorio by mutableStateOf(false)
        private set

    var modoBucle by mutableStateOf(ModoBucle.OFF)
        private set

    var isSongLoading by mutableStateOf(false)
        private set

    var formatoPreferido by mutableStateOf("mp3")
        private set

    private var playbackJob: Job? = null

    fun guardarFormatoPreferido(context: Context, nuevoFormato: String) {
        val formatoLimpio = nuevoFormato.lowercase()
        formatoPreferido = formatoLimpio
        try {
            val prefs = context.getSharedPreferences("spotify_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("formato_preferido", formatoLimpio).apply()
            Log.d("SPOTIFY_DEBUG", "Formato preferido guardado: $formatoLimpio")
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error guardando formato preferido: ${e.message}")
        }
    }

    fun cargarFormatoPreferido(context: Context) {
        try {
            val prefs = context.getSharedPreferences("spotify_prefs", Context.MODE_PRIVATE)
            val fmt = prefs.getString("formato_preferido", "mp3") ?: "mp3"
            formatoPreferido = fmt
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error cargando formato preferido: ${e.message}")
        }
    }

    fun alternarAleatorio() {
        esAleatorio = !esAleatorio
    }

    fun alternarBucle(context: Context? = null) {
        modoBucle = when (modoBucle) {
            ModoBucle.OFF -> ModoBucle.LISTA
            ModoBucle.LISTA -> ModoBucle.CANCION
            ModoBucle.CANCION -> ModoBucle.OFF
        }
        if (context != null) {
            ExoPlayerManager.configurarModoBucle(context, modoBucle == ModoBucle.CANCION)
        }
    }

    fun reproducirPista(
        pista: Pista,
        context: Context? = null,
        listaOrigen: List<Pista>? = null,
        onCambioListaQueue: ((List<Pista>) -> Unit)? = null
    ) {
        playbackJob?.cancel()
        if (!listaOrigen.isNullOrEmpty()) {
            onCambioListaQueue?.invoke(listaOrigen)
        }
        pistaActual = pista
        estaReproduciendo = false
        isSongLoading = true
        Log.d("SPOTIFY_DEBUG", "Iniciando reproducción de pista: ${pista.titulo} - ${pista.artista}")

        playbackJob = viewModelScope.launch {
            try {
                if (context != null) {
                    val localFile = AudioDownloaderManager.obtenerOBuscarAudioFile(context, pista)
                    if (localFile != null && localFile.exists()) {
                        ExoPlayerManager.reproducirArchivoLocal(
                            context = context,
                            audioFile = localFile,
                            pista = pista,
                            onStateChanged = { isPlaying ->
                                estaReproduciendo = isPlaying
                                if (isPlaying) isSongLoading = false
                                try {
                                    MediaNotificationHelper.mostrarNotificacion(
                                        context = context,
                                        pista = pista,
                                        estaReproduciendo = isPlaying,
                                        onPrevious = { anteriorCancion(context) },
                                        onPlayPause = { alternarReproduccion(context) },
                                        onNext = { siguienteCancion(context) }
                                    )
                                } catch (e: Exception) {
                                    Log.e("SPOTIFY_DEBUG", "Aviso en notificación: ${e.message}")
                                }
                            },
                            onPrepared = {
                                isSongLoading = false
                                estaReproduciendo = true
                            },
                            onEnded = {
                                if (modoBucle == ModoBucle.LISTA || modoBucle == ModoBucle.OFF) {
                                    siguienteCancion(context)
                                }
                            }
                        )
                        ExoPlayerManager.configurarModoBucle(context, modoBucle == ModoBucle.CANCION)
                    } else {
                        isSongLoading = false
                    }
                } else {
                    isSongLoading = false
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    isSongLoading = false
                    Log.e("SPOTIFY_DEBUG", "Error cargando pista: ${e.message}", e)
                }
            }
        }
    }

    fun alternarReproduccion(context: Context? = null) {
        if (context != null) {
            ExoPlayerManager.alternarReproduccion(context)
            estaReproduciendo = ExoPlayerManager.getPlayer(context).isPlaying
            pistaActual?.let { pista ->
                try {
                    MediaNotificationHelper.mostrarNotificacion(
                        context = context,
                        pista = pista,
                        estaReproduciendo = estaReproduciendo,
                        onPrevious = { anteriorCancion(context) },
                        onPlayPause = { alternarReproduccion(context) },
                        onNext = { siguienteCancion(context) }
                    )
                } catch (e: Exception) {
                    Log.e("SPOTIFY_DEBUG", "Aviso actualizando notificación: ${e.message}")
                }
            }
        } else if (pistaActual != null) {
            reproducirPista(pistaActual!!, context)
        }
    }

    fun agregarComoSiguienteEnFila(pista: Pista, listaCola: List<Pista> = emptyList(), onListaActualizada: ((List<Pista>) -> Unit)? = null) {
        val listaActual = listaCola.ifEmpty { listOfNotNull(pistaActual) }
        val idxActual = listaActual.indexOfFirst { it.id == pistaActual?.id }

        val nuevaLista = if (idxActual >= 0) {
            val mut = listaActual.toMutableList()
            mut.removeAll { it.id == pista.id }
            mut.add((idxActual + 1).coerceAtMost(mut.size), pista)
            mut
        } else {
            listOf(pista) + listaActual
        }
        onListaActualizada?.invoke(nuevaLista)
        Log.d("SPOTIFY_DEBUG", "Pista '${pista.titulo}' agregada como siguiente en la fila.")
    }

    fun siguienteCancion(context: Context? = null, listaCola: List<Pista> = emptyList()) {
        if (listaCola.isNotEmpty()) {
            val idxActual = listaCola.indexOfFirst { it.id == pistaActual?.id }
            val proxIdx = if (esAleatorio) {
                (0 until listaCola.size).random()
            } else if (idxActual >= 0 && idxActual < listaCola.size - 1) {
                idxActual + 1
            } else {
                0
            }
            reproducirPista(listaCola[proxIdx], context)
        }
    }

    fun anteriorCancion(context: Context? = null, listaCola: List<Pista> = emptyList()) {
        if (listaCola.isNotEmpty()) {
            val idxActual = listaCola.indexOfFirst { it.id == pistaActual?.id }
            val prevIdx = if (idxActual > 0) idxActual - 1 else listaCola.size - 1
            reproducirPista(listaCola[prevIdx], context)
        }
    }

    fun actualizarPistaActual(pista: Pista) {
        pistaActual = pista
    }

    override fun onCleared() {
        super.onCleared()
        ExoPlayerManager.detener()
    }
}
