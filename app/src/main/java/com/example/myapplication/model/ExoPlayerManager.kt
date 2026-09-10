package com.example.myapplication.model

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

object ExoPlayerManager {
    private var exoPlayer: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    fun getPlayer(context: Context): ExoPlayer {
        if (exoPlayer == null) {
            val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
                .setUsage(androidx.media3.common.C.USAGE_MEDIA)
                .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            exoPlayer = ExoPlayer.Builder(context.applicationContext)
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .setWakeMode(androidx.media3.common.C.WAKE_MODE_LOCAL)
                .build().apply {
                    playWhenReady = true
                    repeatMode = Player.REPEAT_MODE_OFF
                }
        }
        return exoPlayer!!
    }

    @OptIn(UnstableApi::class)
    fun reproducirArchivoLocal(
        context: Context,
        audioFile: File,
        pista: Pista,
        onStateChanged: (Boolean) -> Unit,
        onPrepared: () -> Unit = {},
        onEnded: () -> Unit = {}
    ) {
        val player = getPlayer(context)
        player.stop()
        player.clearMediaItems()

        val mediaMetadata = MediaMetadata.Builder()
            .setTitle(pista.titulo)
            .setArtist(pista.artista)
            .setArtworkUri(
                if (pista.portadaUrl.isNotEmpty()) Uri.parse(pista.portadaUrl)
                else Uri.parse("android.resource://${context.packageName}/mipmap/portada_foreground")
            )
            .build()

        val mediaItem = MediaItem.Builder()
            .setUri(Uri.fromFile(audioFile))
            .setMediaMetadata(mediaMetadata)
            .build()

        player.setMediaItem(mediaItem)
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onStateChanged(isPlaying)
                if (isPlaying) {
                    onPrepared()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    onPrepared()
                } else if (playbackState == Player.STATE_ENDED) {
                    onStateChanged(false)
                    onEnded()
                }
            }
        })

        try {
            val serviceIntent = Intent(context.applicationContext, MusicService::class.java)
            context.applicationContext.startService(serviceIntent)
        } catch (e: Exception) {
            Log.e("EXOPLAYER", "Error al iniciar Media3 MusicService: ${e.message}")
        }

        player.prepare()
        player.play()
        Log.d("SPOTIFY_DEBUG", "ExoPlayer (Media3) reproduciendo archivo local: ${audioFile.absolutePath}")
    }

    fun configurarModoBucle(context: Context, esRepetirCancion: Boolean) {
        val player = getPlayer(context)
        if (esRepetirCancion) {
            player.repeatMode = Player.REPEAT_MODE_ONE
        } else {
            player.repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    fun alternarReproduccion(context: Context) {
        val player = getPlayer(context)
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    @OptIn(UnstableApi::class)
    fun getAudioSessionId(context: Context): Int {
        return getPlayer(context).audioSessionId
    }

    fun pausar(context: Context) {
        getPlayer(context).pause()
    }

    fun reanudar(context: Context) {
        getPlayer(context).play()
    }

    fun getPosicionActual(context: Context): Long {
        val player = getPlayer(context)
        return player.currentPosition.coerceAtLeast(0L)
    }

    fun getDuracionTotal(context: Context): Long {
        val player = getPlayer(context)
        val dur = player.duration
        return if (dur > 0) dur else 1L
    }

    fun seekTo(context: Context, posMs: Long) {
        val player = getPlayer(context)
        player.seekTo(posMs.coerceAtLeast(0L))
    }

    fun detener() {
        exoPlayer?.stop()
        exoPlayer?.release()
        exoPlayer = null
    }
}
