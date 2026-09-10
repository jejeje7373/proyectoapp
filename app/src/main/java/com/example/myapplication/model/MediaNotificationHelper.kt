package com.example.myapplication.model

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.support.v4.media.session.MediaSessionCompat
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.myapplication.MainActivity
import com.example.myapplication.R

class MediaNotificationActionHandler : BroadcastReceiver() {
    companion object {
        var onPreviousListener: (() -> Unit)? = null
        var onPlayPauseListener: (() -> Unit)? = null
        var onNextListener: (() -> Unit)? = null

        fun ejecutarEnHiloPrincipal(action: () -> Unit) {
            try {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    try {
                        action()
                    } catch (t: Throwable) {
                        Log.e("MEDIA_ACTION_ERROR", "Error ejecutando accion de control multimedia: ${t.message}", t)
                    }
                }
            } catch (t: Throwable) {
                Log.e("MEDIA_ACTION_ERROR", "Error posteando accion: ${t.message}", t)
            }
        }
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null) return
        val action = intent.action ?: return
        Log.d("MEDIA_ACTION", "BroadcastReceiver recibido: $action")
        ejecutarEnHiloPrincipal {
            when (action) {
                "ACTION_PREVIOUS" -> onPreviousListener?.invoke()
                "ACTION_PLAY_PAUSE" -> onPlayPauseListener?.invoke()
                "ACTION_NEXT" -> onNextListener?.invoke()
            }
        }
    }
}

object MediaNotificationHelper {
    private const val CHANNEL_ID = "music_player_channel"
    private const val NOTIFICATION_ID = 1001
    private var mediaSession: MediaSessionCompat? = null

    fun mostrarNotificacion(
        context: Context,
        pista: Pista,
        estaReproduciendo: Boolean,
        onPrevious: () -> Unit,
        onPlayPause: () -> Unit,
        onNext: () -> Unit
    ) {
        try {
            val appContext = context.applicationContext
            MediaNotificationActionHandler.onPreviousListener = onPrevious
            MediaNotificationActionHandler.onPlayPauseListener = onPlayPause
            MediaNotificationActionHandler.onNextListener = onNext

            val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Reproductor de Música",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Controles de reproducción del sistema"
                    setSound(null, null)
                }
                notificationManager.createNotificationChannel(channel)
            }

            if (mediaSession == null) {
                mediaSession = MediaSessionCompat(appContext, "SpotifySoundCloudMediaSession").apply {
                    isActive = true
                    setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS)
                    setCallback(object : MediaSessionCompat.Callback() {
                        override fun onPlay() {
                            MediaNotificationActionHandler.ejecutarEnHiloPrincipal {
                                MediaNotificationActionHandler.onPlayPauseListener?.invoke()
                            }
                        }
                        override fun onPause() {
                            MediaNotificationActionHandler.ejecutarEnHiloPrincipal {
                                MediaNotificationActionHandler.onPlayPauseListener?.invoke()
                            }
                        }
                        override fun onSkipToNext() {
                            MediaNotificationActionHandler.ejecutarEnHiloPrincipal {
                                MediaNotificationActionHandler.onNextListener?.invoke()
                            }
                        }
                        override fun onSkipToPrevious() {
                            MediaNotificationActionHandler.ejecutarEnHiloPrincipal {
                                MediaNotificationActionHandler.onPreviousListener?.invoke()
                            }
                        }
                    })
                }
            }

            val state = if (estaReproduciendo) {
                android.support.v4.media.session.PlaybackStateCompat.STATE_PLAYING
            } else {
                android.support.v4.media.session.PlaybackStateCompat.STATE_PAUSED
            }

            try {
                val metadataBuilder = android.support.v4.media.MediaMetadataCompat.Builder()
                    .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_TITLE, pista.titulo)
                    .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ARTIST, pista.artista)
                    .putLong(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_DURATION, ExoPlayerManager.getDuracionTotal(appContext))

                try {
                    val largeIcon = BitmapFactory.decodeResource(appContext.resources, R.mipmap.portada_foreground)
                    if (largeIcon != null) {
                        metadataBuilder.putBitmap(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ALBUM_ART, largeIcon)
                    }
                } catch (e: Exception) {
                    Log.e("MEDIA_SESSION", "Error cargando portada bitmap: ${e.message}")
                }

                mediaSession?.setMetadata(metadataBuilder.build())

                mediaSession?.setPlaybackState(
                    android.support.v4.media.session.PlaybackStateCompat.Builder()
                        .setActions(
                            android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY or
                            android.support.v4.media.session.PlaybackStateCompat.ACTION_PAUSE or
                            android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_PAUSE or
                            android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                            android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
                        )
                        .setState(state, ExoPlayerManager.getPosicionActual(appContext), 1.0f)
                        .build()
                )
            } catch (t: Throwable) {
                Log.e("MEDIA_SESSION", "Error al actualizar estado de MediaSession: ${t.message}")
            }

            val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingOpenApp = PendingIntent.getActivity(
                appContext, 0, openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val prevIntent = Intent(appContext, MediaNotificationActionHandler::class.java).apply {
                action = "ACTION_PREVIOUS"
                setPackage(appContext.packageName)
            }
            val pendingPrev = PendingIntent.getBroadcast(
                appContext, 1, prevIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val playPauseIntent = Intent(appContext, MediaNotificationActionHandler::class.java).apply {
                action = "ACTION_PLAY_PAUSE"
                setPackage(appContext.packageName)
            }
            val pendingPlayPause = PendingIntent.getBroadcast(
                appContext, 2, playPauseIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val nextIntent = Intent(appContext, MediaNotificationActionHandler::class.java).apply {
                action = "ACTION_NEXT"
                setPackage(appContext.packageName)
            }
            val pendingNext = PendingIntent.getBroadcast(
                appContext, 3, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val playPauseIcon = if (estaReproduciendo) {
                R.drawable.ic_notification_pause
            } else {
                R.drawable.ic_notification_play
            }

            val largeIcon = try {
                BitmapFactory.decodeResource(appContext.resources, R.mipmap.portada_foreground)
            } catch (t: Throwable) {
                null
            }

            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.mipmap.portada_foreground)
                .setLargeIcon(largeIcon)
                .setContentTitle(pista.titulo)
                .setContentText(pista.artista)
                .setContentIntent(pendingOpenApp)
                .setOngoing(estaReproduciendo)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .addAction(R.drawable.ic_notification_prev, "Anterior", pendingPrev)
                .addAction(playPauseIcon, if (estaReproduciendo) "Pausar" else "Reproducir", pendingPlayPause)
                .addAction(R.drawable.ic_notification_next, "Siguiente", pendingNext)
                .setStyle(
                    androidx.media.app.NotificationCompat.MediaStyle()
                        .setMediaSession(mediaSession?.sessionToken)
                        .setShowActionsInCompactView(0, 1, 2)
                )
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()

            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (t: Throwable) {
            Log.e("NOTIFICATION_ERROR", "Error mostrando mini reproductor de sistema: ${t.message}", t)
        }
    }

    fun ocultarNotificacion(context: Context) {
        try {
            val notificationManager = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)
        } catch (t: Throwable) {
            Log.e("NOTIFICATION_ERROR", "Error ocultando notificacion: ${t.message}")
        }
    }
}
